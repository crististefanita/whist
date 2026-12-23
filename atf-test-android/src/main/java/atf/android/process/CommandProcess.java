package atf.android.process;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.LongSupplier;

/** Waits for the command and its output. An explicit timeout covers both under one monotonic deadline. */
public final class CommandProcess {
    private static final long POLL_NANOS = TimeUnit.MILLISECONDS.toNanos(10);
    private static final int TEXT_LIMIT_BYTES = 4 * 1024 * 1024;
    private static final int BINARY_LIMIT_BYTES = 32 * 1024 * 1024;

    private CommandProcess() { }

    public static Output execute(List<String> command, Map<String, String> environment,
                                 boolean mergeError) throws IOException, InterruptedException {
        return execute(command, null, environment, mergeError);
    }

    public static Output execute(List<String> command, Path directory, Map<String, String> environment,
                                 boolean mergeError) throws IOException, InterruptedException {
        return execute(command, directory, environment, mergeError, false, Deadline.UNBOUNDED);
    }

    public static Output execute(List<String> command, Map<String, String> environment,
                                 Duration timeout, boolean mergeError) throws IOException, InterruptedException {
        return execute(command, null, environment, timeout, mergeError);
    }

    public static Output execute(List<String> command, Path directory, Map<String, String> environment,
                                 Duration timeout, boolean mergeError) throws IOException, InterruptedException {
        return execute(command, directory, environment, mergeError, false, Deadline.startingNow(timeout));
    }

    /** Captures up to 32 MiB of binary stdout and 4 MiB of separate diagnostic text. */
    public static Output executeBinary(List<String> command, Map<String, String> environment)
            throws IOException, InterruptedException {
        return execute(command, null, environment, false, true, Deadline.UNBOUNDED);
    }

    public static Output executeBinary(List<String> command, Map<String, String> environment, Duration timeout)
            throws IOException, InterruptedException {
        return execute(command, null, environment, false, true, Deadline.startingNow(timeout));
    }

    private static Output execute(List<String> command, Path directory, Map<String, String> environment,
                                  boolean mergeError, boolean binary, Deadline deadline)
            throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(mergeError);
        if (directory != null) builder.directory(directory.toFile());
        builder.environment().putAll(environment);
        return collect(start(builder::start, deadline), binary, deadline);
    }

    @FunctionalInterface
    interface Starter { Process start() throws IOException; }

    static Process start(Starter starter, Duration timeout, long started, long budget)
            throws IOException, InterruptedException {
        return start(starter, timeout, started, budget, System::nanoTime);
    }

    static Process start(Starter starter, Duration timeout, long started, long budget, LongSupplier ticks)
            throws IOException, InterruptedException {
        return start(starter, new Deadline(timeout, started, budget, ticks));
    }

    private static Process start(Starter starter, Deadline deadline) throws IOException, InterruptedException {
        CompletableFuture<Process> launched = new CompletableFuture<>();
        background("start", () -> {
            try { launched.complete(starter.start()); }
            catch (IOException | RuntimeException | Error failure) { launched.completeExceptionally(failure); }
        });
        try { return deadline.await(launched); }
        catch (TimeoutException expired) {
            IOException failure = deadline.expired(expired);
            launched.thenAccept(process -> background("late-cleanup", () -> cleanup(process, new LinkedHashMap<>(), failure)));
            throw failure;
        } catch (InterruptedException interrupted) {
            launched.thenAccept(process -> background("late-cleanup", () -> cleanup(process, new LinkedHashMap<>(), interrupted)));
            Thread.currentThread().interrupt();
            throw interrupted;
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof IOException io) throw io;
            throw new IOException("Cannot start command process", failure.getCause());
        }
    }

    static Output collect(Process process, Duration timeout, long started, long budget)
            throws IOException, InterruptedException {
        return collect(process, timeout, started, budget, System::nanoTime);
    }

    static Output collect(Process process, Duration timeout, long started, long budget, LongSupplier ticks)
            throws IOException, InterruptedException {
        return collect(process, false, new Deadline(timeout, started, budget, ticks));
    }

    private static Output collect(Process process, boolean binary, Deadline deadline)
            throws IOException, InterruptedException {
        Map<Long, ProcessHandle> descendants = new LinkedHashMap<>();
        CompletableFuture<byte[]> out = new CompletableFuture<>();
        CompletableFuture<byte[]> err = new CompletableFuture<>();
        boolean complete = false;
        Throwable primary = null;
        try {
            drain(process.getInputStream(), out, binary ? "binary stdout" : "text stdout",
                    binary ? BINARY_LIMIT_BYTES : TEXT_LIMIT_BYTES);
            drain(process.getErrorStream(), err, "text stderr", TEXT_LIMIT_BYTES);
            process.getOutputStream().close();
            while (true) {
                process.descendants().forEach(child -> descendants.put(child.pid(), child));
                checkFailure(out);
                checkFailure(err);
                if (process.waitFor(deadline.poll(), TimeUnit.NANOSECONDS)) break;
            }
            // Inspect both readers while waiting: a blocked stdout must not hide a stderr failure.
            while (!out.isDone() || !err.isDone()) {
                checkFailure(out);
                checkFailure(err);
                TimeUnit.NANOSECONDS.sleep(deadline.poll());
            }
            byte[] stdout = await(out, deadline);
            byte[] stderr = await(err, deadline);
            complete = true;
            return new Output(process.exitValue(), stdout, new String(stderr, StandardCharsets.UTF_8));
        } catch (TimeoutException expired) {
            IOException failure = observedFailure(out);
            if (failure == null) failure = observedFailure(err);
            if (failure == null) failure = deadline.expired(expired);
            primary = failure;
            throw failure;
        } catch (InterruptedException interrupted) {
            primary = interrupted;
            Thread.currentThread().interrupt();
            throw interrupted;
        } catch (IOException | RuntimeException | Error failure) {
            primary = failure;
            throw failure;
        } finally {
            if (!complete) {
                // No unbounded join or synchronous close: a pipe may be held by a descendant.
                cleanup(process, descendants, primary);
            }
        }
    }

    private static void cleanup(Process process, Map<Long, ProcessHandle> descendants, Throwable primary) {
        cleanupAction(() -> process.descendants().forEach(child -> descendants.put(child.pid(), child)), primary);
        for (ProcessHandle child : descendants.values()) {
            cleanupAction(child::destroyForcibly, primary);
        }
        cleanupAction(process::destroyForcibly, primary);
        cleanupAction(() -> closeLater(process.getInputStream()), primary);
        cleanupAction(() -> closeLater(process.getErrorStream()), primary);
    }

    private static void cleanupAction(Runnable action, Throwable primary) {
        try { action.run(); }
        catch (RuntimeException | Error failure) { primary.addSuppressed(failure); }
    }

    private static void drain(InputStream input, CompletableFuture<byte[]> result, String stream, int limit) {
        background("output", () -> {
            try {
                // Read one extra byte to distinguish exact-limit EOF from overflow.
                byte[] bytes = input.readNBytes(limit + 1);
                if (bytes.length > limit) throw new OutputLimitExceeded(stream, limit);
                result.complete(bytes);
            }
            catch (IOException | RuntimeException | Error failure) { result.completeExceptionally(failure); }
            finally { closeLater(input); }
        });
    }

    private static void closeLater(InputStream input) {
        background("close", () -> {
            try { input.close(); }
            catch (IOException ignored) { /* the failed operation has already been reported */ }
        });
    }

    private static void background(String role, Runnable action) {
        // Blocking native pipe I/O must not depend on free virtual-thread carrier slots.
        Thread.ofPlatform().daemon(true).name("atf-command-" + role).start(action);
    }

    private static void checkFailure(CompletableFuture<byte[]> result) throws IOException {
        IOException failure = observedFailure(result);
        if (failure != null) throw failure;
    }

    private static IOException observedFailure(CompletableFuture<byte[]> result) {
        try { result.getNow(null); return null; }
        catch (CompletionException failure) { return readFailure(failure.getCause()); }
    }

    private static byte[] await(CompletableFuture<byte[]> result, Deadline deadline)
            throws IOException, InterruptedException, TimeoutException {
        try { return deadline.await(result); }
        catch (ExecutionException failure) { throw readFailure(failure.getCause()); }
    }

    private static IOException readFailure(Throwable cause) {
        if (cause instanceof OutputLimitExceeded overflow) return overflow;
        return new IOException("Cannot read command output", cause);
    }

    private static final class OutputLimitExceeded extends IOException {
        private OutputLimitExceeded(String stream, int limit) {
            super("Command " + stream + " exceeded its output limit of " + limit + " bytes");
        }
    }

    private record Deadline(Duration timeout, long started, long budget, LongSupplier ticks) {
        private static final Deadline UNBOUNDED = new Deadline(null, 0, 0, System::nanoTime);

        private Deadline { Objects.requireNonNull(ticks, "ticks"); }

        private static Deadline startingNow(Duration timeout) {
            Objects.requireNonNull(timeout);
            if (timeout.isZero() || timeout.isNegative()) throw new IllegalArgumentException("timeout must be positive");
            long started = System.nanoTime();
            long budget;
            try { budget = timeout.toNanos(); }
            catch (ArithmeticException overflow) { budget = Long.MAX_VALUE; }
            return new Deadline(timeout, started, budget, System::nanoTime);
        }

        private long poll() throws TimeoutException {
            return timeout == null ? POLL_NANOS : Math.min(remaining(), POLL_NANOS);
        }

        private <T> T await(CompletableFuture<T> outcome)
                throws InterruptedException, ExecutionException, TimeoutException {
            return timeout == null ? outcome.get() : outcome.get(remaining(), TimeUnit.NANOSECONDS);
        }

        private IOException expired(TimeoutException cause) {
            return new IOException("Command timed out after " + timeout, cause);
        }

        private long remaining() throws TimeoutException {
            long left = budget - (ticks.getAsLong() - started);
            if (left <= 0) throw new TimeoutException("Process and output deadline expired");
            return left;
        }
    }

    public record Output(int exitCode, byte[] stdout, String stderr) {
        public Output { stdout = stdout.clone(); }

        @Override public byte[] stdout() { return stdout.clone(); }
    }
}
