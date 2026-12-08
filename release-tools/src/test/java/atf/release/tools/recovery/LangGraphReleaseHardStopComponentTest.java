package atf.release.tools.recovery;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchService;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;

@AtfComponentTest
@EnabledOnOs(OS.WINDOWS)
class LangGraphReleaseHardStopComponentTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Duration WAIT = Duration.ofSeconds(60);
    private static final String EVIDENCE = "admit-evidence";
    private static final String EVALUATE = "evaluate";
    private static final String VERIFY = "verify-verdict";
    private static final String READY = "READY_FOR_HUMAN_REVIEW";
    private static final String LAUNCHER = """
            const [moduleUrl, root, worker, ...args] = process.argv.slice(1);
            const { runSupervisedWorker } = await import(moduleUrl);
            try {
              process.exitCode = await runSupervisedWorker(root, worker, [...args, String(process.pid)]);
            } catch (error) {
              console.error(error.message);
              process.exitCode = 1;
            }
            """;
    private static final String WORKER = """
            import { spawn } from 'node:child_process';
            import { appendFile, rename, writeFile } from 'node:fs/promises';
            import { join } from 'node:path';
            const [moduleUrl, root, commandLog, resume, stopStage, launcherPid] =
              JSON.parse(process.env.WHIST_RELEASE_RECOVERY_WORKER);
            const { executeReleaseFlow } = await import(moduleUrl);
            const verdict = { exitCode: 0, verdict: 'READY_FOR_HUMAN_REVIEW', verdictSha256: 'a'.repeat(64) };
            const identity = { launcherPid: Number(launcherPid), graphPid: process.pid,
              supervisorPid: Number(process.env.WHIST_RELEASE_RECOVERY_SUPERVISOR_PID) };
            const waitForForce = async () => {
              await new Promise(resolve => setTimeout(resolve, 300_000));
              throw new Error('The forced-stop barrier expired');
            };
            const mark = async (name, value) => {
              const marker = join(root, name);
              await writeFile(`${marker}.pending`, JSON.stringify(value), { flag: 'wx' });
              await rename(`${marker}.pending`, marker);
            };
            const inFlight = async () => {
              const source = `
                import { rename, writeFile } from 'node:fs/promises';
                const [marker, metadata] = process.argv.slice(1);
                const identity = { ...JSON.parse(metadata), commandPid: process.pid };
                await writeFile(marker + '.pending', JSON.stringify(identity), { flag: 'wx' });
                await rename(marker + '.pending', marker);
                await new Promise(resolve => setTimeout(resolve, 300_000));
              `;
              const child = spawn(process.execPath, ['--input-type=module', '-e', source,
                join(root, 'command-active.marker'), JSON.stringify(identity)],
                { stdio: ['ignore', 'inherit', 'inherit'], windowsHide: true });
              await new Promise((resolve, reject) => {
                child.once('error', reject);
                child.once('exit', () => reject(new Error('The in-flight child exited before the graph was stopped')));
              });
            };
            const execute = async stage => {
              if (stopStage === 'in-flight' && stage === 'evaluate') {
                await appendFile(commandLog, stage + ':unaccepted\\n');
                await inFlight();
              }
              await appendFile(commandLog, stage + '\\n');
              return stage === 'admit-evidence' ? { exitCode: 0 } : verdict;
            };
            const graphRunner = async ({pending, dispatch}) => {
              for (const stage of pending) {
                await dispatch(stage);
                if (stage === stopStage) {
                  await mark(`sealed-${stage}.marker`, identity);
                  await waitForForce();
                }
              }
            };
            try {
              const result = await executeReleaseFlow({
                root, binding: { source: 'fixed-source' }, resume: resume === 'true', execute, graphRunner
              });
              console.log(JSON.stringify({ result }));
            } catch (error) {
              console.log(JSON.stringify({ error: error.message }));
              process.exitCode = 1;
            }
            """;

    @Test
    void recoversSealedStagesAfterForcedTermination(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("interrupted"));
        Path commands = scratch.resolve("commands.log");
        Path worker = Files.writeString(scratch.resolve("fixture-worker.mjs"), WORKER);
        try (Run first = start(root, commands, worker, false, EVIDENCE);
             ActiveProcesses active = first.awaitMarker(root.resolve("sealed-admit-evidence.marker"))) {
            kill(active.launcher());
            active.awaitStopped();
            first.assertInterrupted();
        }
        Path admission = root.resolve("01-admit-evidence.json");
        String originalAdmission = digest(admission);
        assertTrue(Files.isRegularFile(root.resolve("execution.lock")), "The next launcher can reopen the existing OS lock file");
        assertEquals(List.of(EVIDENCE), Files.readAllLines(commands), "Only evidence admission ran before the first abrupt termination");

        try (Run second = start(root, commands, worker, true, EVALUATE);
             ActiveProcesses active = second.awaitMarker(root.resolve("sealed-evaluate.marker"))) {
            kill(active.supervisor());
            active.awaitStopped();
            second.assertInterrupted();
        }
        Path evaluation = root.resolve("02-evaluate.json");
        String originalEvaluation = digest(evaluation);
        assertEquals(List.of(EVIDENCE, EVALUATE), Files.readAllLines(commands), "The admitted evidence stage did not run again");

        try (Run finalRun = start(root, commands, worker, true, "")) {
            JsonNode result = finalRun.complete();
            assertEquals("COMPLETE", result.path("status").asText(), "The second restart completes verification");
            assertEquals(READY, result.path("verdict").asText(), "The accepted evaluation determines the final verdict");
            assertEquals(JSON.valueToTree(List.of(EVIDENCE, EVALUATE)), result.path("reused"), "The graph resumes from both accepted receipts");
            assertEquals(JSON.valueToTree(List.of(VERIFY)), result.path("executed"), "Only verification is pending");
        }
        assertEquals(originalAdmission, digest(admission), "The admission receipt retains its original bytes");
        assertEquals(originalEvaluation, digest(evaluation), "The evaluation receipt retains its original bytes");
        assertEquals(List.of(EVIDENCE, EVALUATE, VERIFY), Files.readAllLines(commands), "Each accepted stage executed exactly once");
    }

    @Test
    void excludesLiveCommandsBeforeRetryingUnacceptedStage(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("in-flight"));
        Path commands = scratch.resolve("commands.log");
        Path worker = Files.writeString(scratch.resolve("fixture-worker.mjs"), WORKER);
        String originalAdmission;
        try (Run initial = start(root, commands, worker, false, "in-flight");
             ActiveProcesses active = initial.awaitMarker(root.resolve("command-active.marker"))) {
            assertTrue(active.command() != null && active.command().isAlive(), "The command child is alive inside the in-flight stage");
            assertTrue(!Files.exists(root.resolve("02-evaluate.json")), "The in-flight evaluator has no accepted receipt");
            originalAdmission = digest(root.resolve("01-admit-evidence.json"));

            try (Run competing = start(root, commands, worker, true, "")) {
                competing.assertBusy();
            }
            assertTrue(active.command().isAlive(), "The refused competitor leaves the owned command intact");
            assertEquals(List.of(EVIDENCE, EVALUATE + ":unaccepted"), Files.readAllLines(commands), "Only the lock owner reached commands");
            assertTrue(!Files.exists(root.resolve("02-evaluate.json")), "The contender did not admit the pending evaluator");

            kill(active.graph());
            active.awaitStopped();
            initial.assertInterrupted();
        }
        try (Run resumed = start(root, commands, worker, true, "")) {
            JsonNode result = resumed.complete();
            assertEquals(READY, result.path("verdict").asText(), "The retried evaluator produces the accepted verdict");
            assertEquals(JSON.valueToTree(List.of(EVIDENCE)), result.path("reused"), "Only the already admitted stage is reused");
            assertEquals(JSON.valueToTree(List.of(EVALUATE, VERIFY)), result.path("executed"), "Only unaccepted or new stages run");
        }
        assertEquals(originalAdmission, digest(root.resolve("01-admit-evidence.json")), "The original admission remains byte identical");
        assertEquals(List.of(EVIDENCE, EVALUATE + ":unaccepted", EVALUATE, VERIFY), Files.readAllLines(commands),
                "Retry occurs only after the previous in-flight command has exited");
    }

    private static Run start(Path root, Path commands, Path worker, boolean resume, String stopStage) throws Exception {
        Path output = Files.createTempFile(root.getParent(), "release-hard-stop-", ".log");
        Process child = new ProcessBuilder("node", "--input-type=module", "-e", LAUNCHER,
                resource("release-recovery-supervision.mjs"), root.toString(), worker.toString(),
                resource("release-recovery.mjs"), root.toString(), commands.toString(), Boolean.toString(resume), stopStage)
                .directory(root.getParent().toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        return new Run(child, output);
    }

    private static String resource(String name) {
        return Objects.requireNonNull(LangGraphReleaseHardStopComponentTest.class
                .getResource("/langgraph-shadow/" + name), name).toExternalForm();
    }

    private static void kill(ProcessHandle handle) throws Exception {
        assertTrue(handle.isAlive() && handle.destroyForcibly(), "The live process was forcibly terminated: " + handle.pid());
        handle.onExit().get(WAIT.toSeconds(), TimeUnit.SECONDS);
    }

    private static String digest(Path receipt) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(receipt)));
    }

    private record Run(Process process, Path output) implements AutoCloseable {
        ActiveProcesses awaitMarker(Path marker) throws Exception {
            try (WatchService changes = marker.getFileSystem().newWatchService()) {
                marker.getParent().register(changes, StandardWatchEventKinds.ENTRY_CREATE);
                var markerCreated = new CompletableFuture<Void>();
                Thread observer = Thread.startVirtualThread(() -> observeMarker(marker, changes, markerCreated));
                try {
                    CompletableFuture.anyOf(markerCreated, process.onExit()).get();
                } finally {
                    observer.interrupt();
                    observer.join();
                }
            }
            assertTrue(Files.isRegularFile(marker), "The live graph reached the forced-stop barrier. " + Files.readString(output));
            assertTrue(process.isAlive(), "The graph remained active at the forced-stop point");
            return ActiveProcesses.read(marker);
        }

        private static void observeMarker(Path marker, WatchService changes, CompletableFuture<Void> created) {
            try {
                while (!Files.exists(marker)) {
                    var change = changes.take();
                    change.pollEvents();
                    if (!change.reset() && !Files.exists(marker)) {
                        throw new IllegalStateException("The forced-stop marker directory became unavailable: " + marker.getParent());
                    }
                }
                created.complete(null);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                created.completeExceptionally(interrupted);
            } catch (RuntimeException failure) {
                created.completeExceptionally(failure);
            }
        }

        void assertInterrupted() throws Exception {
            assertTrue(process.waitFor(WAIT.toSeconds(), TimeUnit.SECONDS), "The interrupted launcher exited");
            assertTrue(process.exitValue() != 0, "The launcher reports a forced termination");
        }

        void assertBusy() throws Exception {
            assertEquals(1, process.waitFor(), "A live writer prevents a second supervisor from running commands");
            assertTrue(Files.readString(output).contains("RELEASE_RECOVERY_BUSY"), "The contender identifies the busy execution lock");
        }

        JsonNode complete() throws Exception {
            process.waitFor();
            String response = Files.readString(output);
            assertEquals(0, process.exitValue(), response);
            return JSON.readTree(response).path("result");
        }

        @Override
        public void close() throws Exception {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                process.waitFor(WAIT.toSeconds(), TimeUnit.SECONDS);
            }
        }
    }

    private record ActiveProcesses(ProcessHandle launcher, ProcessHandle supervisor, ProcessHandle graph, ProcessHandle command)
            implements AutoCloseable {
        static ActiveProcesses read(Path marker) throws Exception {
            JsonNode identity = JSON.readTree(Files.readString(marker));
            return new ActiveProcesses(live(identity, "launcherPid"), live(identity, "supervisorPid"), live(identity, "graphPid"),
                    identity.has("commandPid") ? live(identity, "commandPid") : null);
        }

        private static ProcessHandle live(JsonNode identity, String name) {
            return ProcessHandle.of(identity.path(name).asLong()).filter(ProcessHandle::isAlive)
                    .orElseThrow(() -> new IllegalStateException("No live process for " + name));
        }

        void awaitStopped() throws Exception {
            for (ProcessHandle handle : handles()) {
                handle.onExit().get(WAIT.toSeconds(), TimeUnit.SECONDS);
                assertTrue(!handle.isAlive(), "The owned process stopped without manual lock cleanup: " + handle.pid());
            }
        }

        private List<ProcessHandle> handles() {
            return Stream.of(command, graph, supervisor, launcher).filter(Objects::nonNull).toList();
        }

        @Override
        public void close() {
            handles().stream().filter(ProcessHandle::isAlive).forEach(ProcessHandle::destroyForcibly);
        }
    }
}
