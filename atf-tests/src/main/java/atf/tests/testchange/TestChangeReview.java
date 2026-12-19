package atf.tests.testchange;

import atf.tests.testchange.GitTestChangeSnapshot.Change;
import atf.tests.testchange.GitTestChangeSnapshot.Snapshot;
import atf.tests.testchange.TestChangeControls.Control;
import atf.tests.testchange.selectors.StaticProofSelectors;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Associates protected Git changes with one eligible control on the selected review commit. */
public final class TestChangeReview {
    public static final String BASE_PROPERTY = "atf.governance.testChanges.baseRef";
    public static final String BASE_ENV = "ATF_TEST_CHANGE_BASE_REF";

    private static final List<String> TEST_SETS = List.of("test", "unitTest", "androidTest", "rasterTest", "testFixtures");
    private static final Pattern SOURCE = Pattern.compile("(?s)^(.*?/)?src/(?:" + String.join("|", TEST_SETS) + ")/.+");
    private static final Pattern GRADLE = Pattern.compile("^(?:whist-lab-app/(?:.*/)?|atf-ui-browser/)(?:build|settings)\\.gradle(?:\\.kts)?$");
    private static final Set<String> OUTPUTS = Set.of(".git", "target", "build", ".gradle", "artifacts", "node_modules", "release");
    private static final List<String> GATES = List.of(
            "config/source-language-policy.json", "config/launcher-fixture-profile.json",
            "atf-tests/tools/source-language.mjs", "atf-tests/tools/source-language-tokens.mjs",
            "atf-tests/tools/fixture-process.mjs",
            "config/table-sanity-plan.json", "config/report-producers.json", "config/native-storage-components.json",
            "atf-tests/src/main/java/atf/tests/jvm/JavaSourceParser.java",
            "atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java",
            "config/atf-governance-policy.json", "config/atf-test-suites.json", "config/atf-component-collections.json", "config/gradle-app-collections.properties",
            "config/gradle-audit-collections.properties", "config/test-collections.json", "release-tools/config/README.md",
            "release-tools/config/release-platform-rag-policy.json",
            "scripts/run-atf-governance.ps1", "scripts/run-component-suites.ps1",
            "scripts/AtfLauncherCapabilities.ps1", "scripts/run-whist-collection.ps1",
            "scripts/AtfBrowserToolchain.ps1",
            "atf-test-android/tools/AndroidDeviceSetup.psm1",
            "scripts/AtfLocalPaths.ps1", "scripts/run-documentation-governance.ps1", "scripts/run-jvm-inventory.ps1",
            "scripts/run-code-quality.ps1", "scripts/AtfCodeQualityProcess.ps1", "scripts/AtfCodeQualityEvidence.ps1",
            "scripts/run-gradle-code-quality.ps1", "scripts/AtfGradleNativeAnalysis.ps1",
            "atf-tests/tools/android-user-ownership.test.mjs",
            "scripts/export-card-table-ui.ps1",
            "scripts/AtfQualificationSnapshot.ps1", "scripts/AtfTestChangeBatch.ps1", "scripts/AtfComponentJvm.ps1",
            "scripts/AtfComponentSelection.ps1",
            "scripts/AtfTestChangeAdmission.ps1", "scripts/AtfStandaloneJava.ps1",
            "scripts/AtfComponentResume.ps1", "scripts/AtfComponentWorkspace.ps1", "scripts/AtfComponentMaven.ps1",
            "scripts/AtfMavenCache.ps1",
            "scripts/AtfCompilerIdentity.ps1", "scripts/AtfComponentMavenReuse.ps1",
            "scripts/Get-AtfSourceInputs.ps1", "scripts/Copy-AtfSourceInputs.ps1", "scripts/AtfSigningSourcePolicy.ps1", "scripts/AtfFileDigest.ps1",
            "scripts/AtfAndroidUserOwnership.ps1", "scripts/Invoke-AtfAndroidDisposableUser.ps1",
            "atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationTerminologyRules.java",
            "atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java",
            "atf-tests/tools/release-test-scope.mjs", "atf-tests/tools/component-evidence-scope.mjs",
            "atf-tests/tools/prepare-component-reuse.mjs", "atf-tests/tools/component-reuse-binding.mjs",
            "atf-tests/tools/component-source-check.mjs", "atf-tests/tools/qualification-temp-root.mjs",
            "atf-tests/tools/release-version.mjs",
            "atf-tests/tools/visual-change-contracts.mjs", "atf-tests/tools/visual-contract-sources.mjs",
            "atf-tests/tools/github-retention-seal.mjs", "atf-tests/tools/collect-github-release-retention.mjs",
            "atf-tests/tools/verify-release-git-snapshot.mjs",
            "atf-tests/tools/android-e2e-provenance.mjs", "atf-tests/tools/android-e2e-evidence.mjs",
            "atf-tests/tools/source-input-identity.mjs",
            "atf-tests/tools/prepare-android-e2e.mjs", "atf-tests/tools/apply-android-e2e.mjs",
            "whist-lab-app/ai-lab/tools/testing/corpus-publication.test.mjs",
            "whist-lab-app/ai-lab/tools/qualification/learning-batches-hard-stop-child.mjs",
            "atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java",
            "atf-ui-browser/tests/whist-surface-contract.test.mjs",
            "atf-ui-browser/tests/shared-presentation.test.mjs", "atf-ui-browser/tests/trick-playback.mjs",
            "atf-ui-browser/tests/fixtures.mjs",
            "atf-ui-browser/tests/responsive-surface.test.mjs", "atf-ui-browser/tests/responsive-game.mjs",
            "atf-ui-browser/tests/packaged-sanity.mjs",
            "atf-tests/tools/evaluate-release-rag.mjs", "atf-tests/tools/atf-component-ownership.mjs",
            "atf-tests/tools/component-compiler-inputs.mjs",
            "config/atf-component-dependencies.json", "config/atf-component-reader-seals.json", "atf-tests/tools/atf-component-dependencies.mjs",
            "atf-tests/tools/component-qualification-context.mjs",
            "atf-tests/tools/atf-dependency-references.mjs", "atf-tests/tools/atf-script-references.mjs",
            "atf-tests/tools/atf-dependency-cli.mjs",
            ".atf-signing/.gitignore", ".atf-signing/README.md",
            ".atf-signing/whist-android-test.pem", ".atf-signing/whist-android-test.fingerprint",
            "release-tools/.atf-signing/.gitignore", "release-tools/.atf-signing/README.md",
            "release-tools/.atf-signing/whist-android-test.pem", "release-tools/.atf-signing/whist-android-test.fingerprint");
    private static final List<String> GATE_DIRECTORIES = List.of(
            "atf-tests/src/main/java/atf/tests/testchange/", "atf-tests/src/main/java/atf/tests/quality/", "config/quality/",
            "release-tools/src/main/java/", "release-tools/scripts/",
            "whist-lab-app/gradle/", ".github/workflows/");

    private TestChangeReview() { }

    public static Result inspect(Path root, String explicitBase, Map<String, String> environment, LocalDate today)
            throws IOException, InterruptedException {
        return review(root, explicitBase, environment, today).result();
    }

    public static Result verify(Path root, String explicitBase, Map<String, String> environment, LocalDate today)
            throws IOException, InterruptedException {
        Review review = review(root, explicitBase, environment, today);
        if (!review.result().diagnostics().isEmpty() || review.verified().isEmpty()) return review.result();
        String configured = environment.get(TestChangeProof.ROOT_ENV);
        Path proofRoot = configured == null || configured.isBlank() ? null : Path.of(configured);
        String diff = GitTestChangeSnapshot.proofDiff(review.snapshot());
        var continuations = new ArrayList<TestChangeProof.Continuation>();
        for (Control control : review.verified().values()) {
            var admitted = TestChangeProof.verify(plan(review.snapshot(), control, diff), review.snapshot().root(), proofRoot);
            if (admitted != null) continuations.add(admitted);
        }
        if (!diff.equals(GitTestChangeSnapshot.proofDiff(review.snapshot())))
            throw TestChangeProof.failure("DIFF", "review moved during proof admission");
        var result = review.result();
        return new Result(result.base(), result.protectedPaths(), result.diagnostics(), List.copyOf(continuations));
    }

    public static Generation prepareProofGeneration(Path root, String explicitBase, String requestedControl,
                                                     LocalDate today) throws IOException, InterruptedException {
        long started = System.nanoTime();
        Review review = proofReview(root, explicitBase, today);
        var controlIds = review.verified().keySet().stream().toList();
        if (!requestedControl.isBlank() && !controlIds.contains(requestedControl)) {
            throw TestChangeProof.failure("CONTROL", requestedControl + " must authorize this diff as VERIFIED");
        }
        if (!controlIds.isEmpty()) {
            String diff = GitTestChangeSnapshot.proofDiff(review.snapshot());
            for (Control control : review.verified().values()) plan(review.snapshot(), control, diff);
        }
        GitTestChangeSnapshot.assertReviewStillCurrent(review.snapshot());
        long elapsedMs = Math.max(0, (System.nanoTime() - started) / 1_000_000);
        return new Generation(review.result(), controlIds,
                new GenerationMeasurements(1, 1, controlIds.isEmpty() ? 0 : 1,
                        controlIds.isEmpty() ? 1 : 2, elapsedMs));
    }

    public static TestChangeProof.Plan proofPlan(Path root, String base, String id, LocalDate today)
            throws IOException, InterruptedException {
        Review review = proofReview(root, base, today);
        Control control = review.verified().get(id);
        if (control == null) throw TestChangeProof.failure("CONTROL", id + " must authorize this diff as VERIFIED");
        return plan(review.snapshot(), control, GitTestChangeSnapshot.proofDiff(review.snapshot()));
    }

    public static List<String> requiredProofs(Path root, String base, String expectedCommit, LocalDate today)
            throws IOException, InterruptedException {
        return requiredProofPlans(root, base, expectedCommit, today).stream()
                .map(plan -> plan.identity().id()).toList();
    }

    public static List<TestChangeProof.Plan> requiredProofPlans(Path root, String base, String expectedCommit, LocalDate today)
            throws IOException, InterruptedException {
        Review review = proofReview(root, base, today);
        if (!review.snapshot().head().equals(expectedCommit))
            throw TestChangeProof.failure("COMMIT", "staged checkout moved");
        String diff = GitTestChangeSnapshot.proofDiff(review.snapshot());
        var required = new ArrayList<TestChangeProof.Plan>();
        for (Control control : review.verified().values()) {
            required.add(plan(review.snapshot(), control, diff));
        }
        return List.copyOf(required);
    }

    private static Review proofReview(Path root, String base, LocalDate today) throws IOException, InterruptedException {
        Review review = review(root, base, Map.of("CI", "true"), today);
        if (!review.result().diagnostics().isEmpty())
            throw TestChangeProof.failure("REVIEW", String.join("\n", review.result().diagnostics()));
        return review;
    }

    private static TestChangeProof.Plan plan(Snapshot snapshot, Control control, String diff) throws IOException {
        if (control.checks() == null) throw TestChangeProof.failure("CHECKS", control.id() + " requires positive and negative checks");
        return new TestChangeProof.Plan(
                new TestChangeProof.Identity(control.id(), snapshot.base(), snapshot.head(), diff), control.checks());
    }

    private static Review review(Path root, String explicitBase, Map<String, String> environment, LocalDate today)
            throws IOException, InterruptedException {
        boolean ci = environment.containsKey("CI") && !"false".equalsIgnoreCase(environment.get("CI"));
        String ref = explicitBase == null || explicitBase.isBlank() ? environment.get(BASE_ENV) : explicitBase;
        if ((ref == null || ref.isBlank()) && ci)
            throw new IOException("TEST-CHANGE-BASE: CI requires " + BASE_PROPERTY + " or " + BASE_ENV);
        Snapshot snapshot = GitTestChangeSnapshot.read(root, ref == null || ref.isBlank() ? "HEAD" : ref.strip(), ci);
        var controls = controls(snapshot);
        var diagnostics = new TreeSet<String>();
        var distinct = new HashSet<String>();
        var verified = new TreeMap<String, Control>();
        var selected = new TreeMap<String, Control>();
        for (Change change : snapshot.changes()) {
            if (!protectedPath(change.path())) continue;
            distinct.add(change.path());
            String violation = violation(change, controls, snapshot.base(), today, verified, selected);
            if (violation != null) diagnostics.add(violation);
        }
        if (diagnostics.isEmpty()) {
            var selectors = new TreeSet<String>();
            for (Control control : selected.values()) if (control.checks() != null) {
                selectors.addAll(control.checks().positive());
                selectors.addAll(control.checks().negative());
            }
            StaticProofSelectors.validate(snapshot.root(), List.copyOf(selectors));
        }
        return new Review(snapshot, new Result(snapshot.base(), distinct.size(), List.copyOf(diagnostics)), verified);
    }

    private static List<Control> controls(Snapshot snapshot) throws IOException {
        var controls = new ArrayList<Control>();
        var ids = new HashSet<String>();
        for (String relative : snapshot.documents()) {
            Path file = snapshot.root().resolve(relative);
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !file.toRealPath().equals(file))
                throw new IOException("TEST-CHANGE-DOC: expected a regular project document " + relative);
            for (Control control : TestChangeControls.parse(Files.readString(file), relative)) {
                if (!ids.add(control.id())) throw new IOException("TEST-CHANGE-ID: duplicate " + control.id() + " in " + relative);
                controls.add(control);
            }
        }
        return List.copyOf(controls);
    }

    private static String violation(Change change, List<Control> controls, String base, LocalDate today,
                                    Map<String, Control> verified, Map<String, Control> selected) {
        String key = change.kind() + " " + change.path();
        if (!TestChangeControls.exactPath(change.path())) return "TEST-CHANGE-PATH: " + key;
        if (!Set.of("A", "M", "D").contains(change.kind())) return "TEST-CHANGE-GIT-STATE: " + key;
        var matching = controls.stream().filter(control -> control.paths().contains(change.path())
                && control.authorizesReview() && control.base().equals(base)).toList();
        if (matching.isEmpty()) return "TEST-CHANGE-UNCOVERED: " + key + " (base " + base + ")";
        var current = matching.stream().filter(control -> !control.expires().isBefore(today)).toList();
        if (current.isEmpty()) return "TEST-CHANGE-EXPIRED: " + key + " " + ids(matching);
        var eligible = change.kind().equals("D") ? current.stream().filter(Control::allowDelete).toList() : current;
        if (eligible.isEmpty()) return "TEST-CHANGE-DELETE: " + key + " needs allowDelete: true";
        if (eligible.size() > 1) return "TEST-CHANGE-AMBIGUOUS: " + key + " " + ids(eligible);
        Control control = eligible.getFirst();
        selected.put(control.id(), control);
        if (control.status().equals("VERIFIED")) verified.put(control.id(), control);
        return null;
    }

    private static List<String> ids(List<Control> controls) {
        return controls.stream().map(Control::id).sorted().toList();
    }

    static boolean protectedPath(String path) {
        var source = SOURCE.matcher(path);
        if (source.matches()) {
            boolean editorial = path.endsWith(".md") && !path.matches("(?s)(?:.*/)?src/[^/]+/(?:assets|res|resources)/.*");
            return !editorial && !generated(source.group(1));
        }
        if (generated(path)) return false;
        if (path.startsWith("atf-ui-browser/tests/"))
            return !path.endsWith(".md") || path.matches("atf-ui-browser/tests/(?:assets|res|resources|fixtures)/.*");
        return path.equals("pom.xml") || path.endsWith("/pom.xml") || GRADLE.matcher(path).matches()
                || GATES.contains(path) || GATE_DIRECTORIES.stream().anyMatch(path::startsWith)
                || path.startsWith("atf-tests/tools/") && path.endsWith(".test.mjs");
    }

    private static boolean generated(String path) {
        if (path == null) return false;
        int sourceBoundary = path.indexOf("/src/");
        String generatedArea = sourceBoundary < 0 ? path : path.substring(0, sourceBoundary);
        for (String segment : generatedArea.split("/")) if (OUTPUTS.contains(segment)) return true;
        return false;
    }

    static List<String> protectedPathspecs() {
        var specs = new ArrayList<>(GATES);
        specs.addAll(GATE_DIRECTORIES);
        specs.addAll(List.of("pom.xml", ":(glob)**/pom.xml", ":(glob)whist-lab-app/**/build.gradle*",
                ":(glob)whist-lab-app/**/settings.gradle*", ":(glob)atf-tests/tools/**/*.test.mjs",
                "atf-ui-browser/build.gradle", "atf-ui-browser/settings.gradle", "atf-ui-browser/tests/"));
        for (String set : TEST_SETS) specs.add(":(glob)**/src/" + set + "/**");
        return specs;
    }

    private record Review(Snapshot snapshot, Result result, Map<String, Control> verified) { }

    public record Result(String base, int protectedPaths, List<String> diagnostics,
                         List<TestChangeProof.Continuation> continuations) {
        public Result(String base, int protectedPaths, List<String> diagnostics) {
            this(base, protectedPaths, diagnostics, List.of());
        }
    }

    public record Generation(Result result, List<String> controls, GenerationMeasurements measurements) { }
    public record GenerationMeasurements(int snapshotPasses, int reviewPasses, int protectedDiffDigests,
                                         int stableCheckoutChecks, long elapsedMs) { }
}
