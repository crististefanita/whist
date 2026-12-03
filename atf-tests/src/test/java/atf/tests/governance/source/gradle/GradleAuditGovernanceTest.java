package atf.tests.governance.source.gradle;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import java.nio.file.Files;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static atf.testkit.assertions.AuditedAssertions.*;

/** Source ownership and coverage gates for the JUnit 4 fixture variant; no reporting-library exception. */
@AtfComponentTest
public final class GradleAuditGovernanceTest {
    private static final Pattern QUALITY_GRAPH_FENCE = Pattern.compile(
            "(?ms)^\\s*current\\.taskGraph\\.whenReady\\s*\\{.*?instanceof\\s+Test\\s*\\|\\|\\s*task\\.name\\s*==~\\s*/([^/]+)/"
                    + ".*?if\\s*\\(\\s*!forbidden\\.isEmpty\\(\\)\\s*\\)\\s*\\{\\s*throw\\s+new\\s+GradleException\\b");

    @Test void qualityInventoryRejectsTestExecutionAndApkTasksWhileAllowingCompilerDependencies() throws Exception {
        var fence = QUALITY_GRAPH_FENCE.matcher(qualityInventory());
        assertTrue(fence.find(), "The inventory rejects forbidden work in the graph callback, before task execution");
        var forbidden = Pattern.compile(fence.group(1));
        for (String task : List.of("assembleDebug", "installDebug", "connectedDebugAndroidTest", "packageRelease",
                "packageDebugAndroidTest", "bundleRelease", "signReleaseBundle")) {
            assertTrue(forbidden.matcher(task).matches(), "Quality inventory rejects " + task);
        }
        for (String task : List.of("compileDebugAndroidTestJavaWithJavac", "compileHistoryRasterTestJava",
                "packageDebugResources", "processDebugManifestForPackage", "bundleLibCompileToJarDebug")) {
            assertFalse(forbidden.matcher(task).matches(), "Quality inventory allows compiler prerequisite " + task);
        }
    }

    @Test void qualityInventoryOwnsEachAndroidCompilerRoleAndUsesActualCompilationInputs() throws Exception {
        String inventory = qualityInventory();
        assertTrue(inventory.contains("compileDebugJavaWithJavac: 'production'")
                && inventory.contains("compileReleaseJavaWithJavac: 'production'"),
                "Debug and release implementations retain separate production compiler identities");
        assertTrue(inventory.contains("compileDebugUnitTestJavaWithJavac: 'test'")
                && inventory.contains("compileDebugAndroidTestJavaWithJavac: 'test'")
                && inventory.contains("compileHistoryRasterTestJava = 'test'"),
                "Unit, instrumentation and raster inputs are compiled and attributed to test scope");
        assertTrue(inventory.contains("compile.source.files") && inventory.contains("compile.destinationDirectory")
                && inventory.contains("compile.classpath.files") && inventory.contains("bootClasspath"),
                "The inventory reads sources, bytecode and dependencies from JavaCompile and the Android SDK");
    }

    private static String qualityInventory() throws Exception {
        return Files.readString(GovernanceProject.locateProjectRoot().resolve("whist-lab-app/gradle/quality-inventory.init.gradle"));
    }

    @Test void everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase() throws Exception {
        var root = GovernanceProject.locateProjectRoot(); var found = new TreeMap<String, String>();
        var sources = new TreeMap<String, atf.governance.jvm.JavaSourceFacts>();
        var files = GovernanceProject.sources(root).stream().filter(file -> file.test() && file.module().startsWith("whist-lab-app/")
                && file.file().getFileName().toString().endsWith("Test.java")).map(file -> file.file()).toList();
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, files)) {
            for (var input : context.sources()) {
                var source = input.facts();
                if (!usesJUnit4Test(source)) continue;
                String name = input.path().getFileName().toString();
                assertFalse(source.packageName().isBlank(), "Each test has an explicit package: " + input.path());
                String owner = source.packageName() + "." + name.substring(0, name.length() - 5);
                boolean isolatedUnit = isolatedUnit(root, input.path());
                assertTrue(isolatedUnit || source.codeOnly().matches("(?s).*\\bextends\\s+(?:atf\\.gradle\\.audit\\.)?GradleAuditedTest\\b.*"),
                        "Every component must capture inputs and assertions; isolated unit tests use the declared unit source set or verified unit task: " + owner);
                found.put(owner, isolatedUnit ? "unit" : "audited");
                sources.put(owner, source);
            }
            assertFalse(found.isEmpty(), "The Gradle source perimeter cannot be empty");
            var catalogRows = Files.readAllLines(root.resolve("config/gradle-audit-collections.properties"));
            assertEquals(List.of(), gradleOwnershipViolations(found.keySet(), catalogRows),
                    "Every class has one known layer, without missing, duplicate or obsolete owners");
            found.forEach((owner, layer) -> {
                String declaredLayer = catalogRows.stream().filter(row -> row.startsWith(owner + "="))
                        .map(row -> row.substring(row.indexOf('=') + 1)).findFirst().orElse(null);
                assertEquals(List.of(), unitBoundaryViolations(layer.equals("unit"), sources.get(owner), declaredLayer),
                        "Source-set and reporting boundaries for " + owner);
            });
        }
    }

    @Test void unitDeclarationsCannotHideAnAuditedComponentOrReportingDependency() {
        assertEquals(List.of("unit outside isolated source set"),
                unitBoundaryViolations(false, "class Case extends GradleAuditedTest {}", "unit"));
        assertEquals(List.of("isolated source must declare unit"),
                unitBoundaryViolations(true, "import org.junit.Test; class Case {}", "component"));
        for (String source : List.of("import static atf.gradle.audit.assertions.GradleAssertions.*;",
                "class Case extends GradleAuditedTest {}", "class Case { void check() { atf.gradle.audit.GradleInputs.fixture(\"data\"); } }",
                "import atf.reporting.extent.session.ExtentReportSession;")) {
            assertEquals(List.of("isolated unit uses component reporting"), unitBoundaryViolations(true, source, "unit"), source);
        }
    }

    @Test void rawJunitUnitsAndAuditedComponentsRetainTheirDeclaredBoundaries() {
        assertEquals(List.of(), unitBoundaryViolations(true, "import org.junit.Test; import static org.junit.Assert.*;", "unit"));
        assertEquals(List.of(), unitBoundaryViolations(true,
                "// atf.reporting is absent\nclass Case { String message = \"GradleAuditedTest and atf.gradle.audit are unavailable\"; }", "unit"));
        assertEquals(List.of(), unitBoundaryViolations(false, "class Case extends GradleAuditedTest {}", "component"));
        assertEquals(List.of(), unitBoundaryViolations(false, "class Case extends GradleAuditedTest {}", "governance"));
        var catalog = List.of("example.CaseTest=unit", "example.ExtraTest=unit");
        for (String owner : List.of("example.CaseTest", "example.ExtraTest")) {
            assertTrue(unitTaskOwnsClass(owner, catalog, unitBuild()),
                    "The raw task includes both approved class paths and the audited task excludes both");
        }
    }

    @Test void rawUnitTaskRejectsIncompleteDynamicOrAmbiguousSelectors() {
        String task = unitBuild();
        var catalog = List.of("example.CaseTest=unit", "example.ExtraTest=unit");
        for (String invalid : List.of(
                task.replace("exclude unitTestClasses", ""),
                task.replace("include unitTestClasses", ""),
                task.replace("include unitTestClasses", "include otherClasses"),
                task.replace("example/CaseTest.class", "different/CaseTest.class"),
                task.replace("example/ExtraTest.class", "example/CaseTest.class"),
                task.replace("example/CaseTest.class", "**/CaseTest.class"),
                task.replace("example/ExtraTest.class", "example/UnownedTest.class"),
                task.replace("include unitTestClasses", "include unitTestClasses.findAll { true }"),
                task + "\nunitTestClasses += [\"example/UnownedTest.class\"]\n")) {
            assertFalse(unitTaskOwnsClass("example.CaseTest", catalog, invalid),
                    "Catalog membership cannot repair an incomplete, dynamic or ambiguous selector");
        }
        assertFalse(unitTaskOwnsClass("example.CaseTest", List.of("example.CaseTest=unit", "example.ExtraTest=component"), task),
                "The raw task cannot admit a component through a neighbouring selector");
    }

    private static String unitBuild() {
        return "def unitTestClasses = [\"example/CaseTest.class\", \"example/ExtraTest.class\"]\n"
                + "tasks.register(\"unitTest\", Test) {\n testClassesDirs = sourceSets.test.output.classesDirs\n"
                + " classpath = sourceSets.test.runtimeClasspath\n include unitTestClasses\n}\n"
                + "tasks.named(\"test\", Test) {\n exclude unitTestClasses\n}\n";
    }

    private static List<String> unitBoundaryViolations(boolean isolated, String source, String declared) {
        return unitBoundaryViolations(isolated, atf.governance.jvm.JavaSourceFacts.parse(source), declared);
    }

    private static List<String> unitBoundaryViolations(boolean isolated, atf.governance.jvm.JavaSourceFacts source, String declared) {
        var violations = new java.util.ArrayList<String>();
        if (!isolated && "unit".equals(declared)) violations.add("unit outside isolated source set");
        if (isolated && !"unit".equals(declared)) violations.add("isolated source must declare unit");
        if (isolated && usesComponentReporting(source))
            violations.add("isolated unit uses component reporting");
        return violations;
    }

    private static boolean usesComponentReporting(atf.governance.jvm.JavaSourceFacts source) {
        return source.references().stream().map(reference -> reference.name())
                .anyMatch(name -> name.equals("GradleAuditedTest") || name.startsWith("atf.gradle.audit.") || name.startsWith("atf.reporting."));
    }

    private static boolean isolatedUnit(java.nio.file.Path root, java.nio.file.Path file) throws Exception {
        String relative = root.relativize(file).toString().replace('\\', '/');
        if (relative.contains("/src/unitTest/")) return true;
        String authoredRoot = "whist-lab-app/game-core/src/test/java/";
        if (!relative.startsWith(authoredRoot) || !relative.endsWith(".java")) return false;
        String owner = relative.substring(authoredRoot.length(), relative.length() - 5).replace('/', '.');
        return unitTaskOwnsClass(owner, Files.readAllLines(root.resolve("config/gradle-audit-collections.properties")),
                Files.readString(root.resolve("whist-lab-app/game-core/build.gradle")));
    }

    /** The local game-core contract has a separately selected unit task over its standard test source set. */
    private static boolean unitTaskOwnsClass(String owner, List<String> catalog, String build) {
        var uses = build.lines().map(String::strip).filter(line -> line.contains("unitTestClasses")).toList();
        if (uses.size() != 3 || !uses.get(1).equals("include unitTestClasses")
                || !uses.get(2).equals("exclude unitTestClasses")) return false;
        var declaration = java.util.regex.Pattern.compile("def unitTestClasses = \\[(.*)]").matcher(uses.getFirst());
        if (!declaration.matches()) return false;
        var owners = new java.util.HashSet<String>();
        for (String entry : declaration.group(1).split(", ", -1)) {
            if (!entry.matches("\"\\w+(?:/\\w+)+\\.class\"")) return false;
            String selected = entry.substring(1, entry.length() - 7).replace('/', '.');
            if (!owners.add(selected) || !catalog.contains(selected + "=unit")) return false;
        }
        return owners.contains(owner)
                && hasTaskLines(build, "tasks.register(\"unitTest\", Test) {", "testClassesDirs = sourceSets.test.output.classesDirs",
                        "classpath = sourceSets.test.runtimeClasspath", "include unitTestClasses")
                && hasTaskLines(build, "tasks.named(\"test\", Test) {", "exclude unitTestClasses");
    }

    private static boolean hasTaskLines(String build, String declaration, String... required) {
        var lines = build.lines().toList();
        int start = lines.indexOf(declaration);
        if (start < 0) return false;
        var body = lines.subList(start + 1, lines.size()).stream().takeWhile(line -> !line.equals("}"))
                .map(String::strip).toList();
        return body.containsAll(List.of(required));
    }

    @Test void inventoryRecognizesExplicitAndWildcardJUnit4ImportsWithoutTreatingJupiterAsJUnit4() {
        assertTrue(usesJUnit4Test("import org.junit.Test; class Explicit {}"));
        assertTrue(usesJUnit4Test("import org.junit.*; class Wildcard {}"));
        assertFalse(usesJUnit4Test("import org.junit.jupiter.api.Test; class Jupiter {}"));
        assertFalse(usesJUnit4Test("// import org.junit.Test;\nclass Comment {}"));
        assertFalse(usesJUnit4Test("class Literal { String example = \"import org.junit.Test;\"; }"));
    }

    @Test void gradleInventoryRejectsMissingDuplicateAndUnknownLayerOwners() {
        var live = java.util.Set.of("alpha.ComponentTest", "beta.UnitTest");
        assertEquals(List.of(), gradleOwnershipViolations(live,
                List.of("alpha.ComponentTest=component", "beta.UnitTest=unit")));
        assertEquals(List.of("missing Gradle owner: beta.UnitTest"), gradleOwnershipViolations(live,
                List.of("alpha.ComponentTest=component")));
        assertEquals(List.of("duplicate Gradle owner: alpha.ComponentTest"), gradleOwnershipViolations(live,
                List.of("alpha.ComponentTest=component", "alpha.ComponentTest=component", "beta.UnitTest=unit")));
        assertEquals(List.of("unknown Gradle layer: alpha.ComponentTest=integration"), gradleOwnershipViolations(live,
                List.of("alpha.ComponentTest=integration", "beta.UnitTest=unit")));
        assertEquals(List.of("unknown Gradle owner: obsolete.Test"), gradleOwnershipViolations(live,
                List.of("alpha.ComponentTest=component", "beta.UnitTest=unit", "obsolete.Test=unit")));
    }

    private static List<String> gradleOwnershipViolations(java.util.Set<String> live, List<String> rows) {
        var owners = new java.util.LinkedHashMap<String, String>();
        var violations = new java.util.ArrayList<String>();
        for (String row : rows) {
            if (row.isBlank() || row.startsWith("#")) continue;
            String[] pair = row.split("=", -1);
            if (pair.length != 2 || pair[0].isBlank()) {
                violations.add("invalid Gradle owner row: " + row);
                continue;
            }
            if (owners.putIfAbsent(pair[0], pair[1]) != null) {
                violations.add("duplicate Gradle owner: " + pair[0]);
                continue;
            }
            if (!List.of("unit", "component", "governance", "learning").contains(pair[1]))
                violations.add("unknown Gradle layer: " + row);
        }
        for (String owner : live) if (!owners.containsKey(owner)) violations.add("missing Gradle owner: " + owner);
        for (String owner : owners.keySet()) if (!live.contains(owner)) violations.add("unknown Gradle owner: " + owner);
        return List.copyOf(violations);
    }

    private static boolean usesJUnit4Test(String source) {
        return usesJUnit4Test(atf.governance.jvm.JavaSourceFacts.parse(source));
    }

    private static boolean usesJUnit4Test(atf.governance.jvm.JavaSourceFacts source) {
        return source.importFacts().stream().anyMatch(imported -> !imported.isStatic()
                && List.of("org.junit.Test", "org.junit.*").contains(imported.qualifiedName()));
    }

    @Test void productTestsDoNotKeepRawJUnitAssertionsBesideTheAuditFacade() throws Exception {
        var root = GovernanceProject.locateProjectRoot(); var violations = new java.util.ArrayList<String>();
        var files = GovernanceProject.sources(root).stream().filter(file -> file.test() && file.module().startsWith("whist-lab-app/")
                && !file.module().endsWith("/test-audit")).map(file -> file.file()).toList();
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, files)) {
            for (var source : context.sources()) {
                String relative = root.relativize(source.path()).toString().replace('\\', '/');
                if (!isolatedUnit(root, source.path()) && source.facts().containsNamespace("org.junit.Assert")) violations.add(relative);
            }
        }
        assertEquals(List.of(), violations, "Helpers and parametrized cases use the same evaluated-assertion capture");
    }

    @Test void auditDependenciesRemainTestOnlyAndTheInventoryGateIsMandatory() throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        String bridge = Files.readString(root.resolve("whist-lab-app/gradle/component-audit.gradle"));
        assertTrue(bridge.contains("dependencies.add('testImplementation'"), "The fixture variant is attached only to test compilation/runtime");
        assertFalse(bridge.contains("dependencies.add('implementation'"), "Android runtime variants cannot consume reporting or JUnit fixtures");
        assertTrue(bridge.contains("GradleReportVerifier"), "Every passing task must reconcile original JUnit with actual HTML");
        assertTrue(bridge.contains("reports.html.required = false"), "Gradle's duplicate presentation is disabled");
        assertTrue(bridge.contains("maxParallelForks = 1"), "The shared report owner does not claim unqualified parallel execution");
    }

    @Test void thePureJvmEntryUsesTheSameAuditWithoutConfiguringAndroid() throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        String settings = Files.readString(root.resolve("whist-lab-app/algorithm-build/settings.gradle"));
        String build = Files.readString(root.resolve("whist-lab-app/algorithm-build/build.gradle"));
        assertTrue(settings.contains("include(\":test-audit\")"), "The JVM-only reactor resolves the same test fixture variant");
        assertTrue(build.contains("component-audit.gradle"), "There is one audit configuration for both Gradle entrypoints");
        assertFalse(settings.contains("com.android"), "Offline algorithm tests do not configure the Android plugin");
    }

    @Test void coreBatchesHaveOneDeclaredBudgetAndSeparatePolicyExperiments() throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        String bridge = Files.readString(root.resolve("whist-lab-app/gradle/component-audit.gradle"));
        String core = Files.readString(root.resolve("whist-lab-app/game-core/build.gradle"));
        assertEquals(List.of(), coreBatchViolations(bridge, core), "Shared worker budget and isolated policy experiments");
    }

    @Test void coreBatchPolicyDetectsTheOldHeapOverrideAndEarlyExit() {
        String shared = "maxHeapSize = '512m'\nmaxParallelForks = 1\nfailFast = true";
        String core = "tasks.withType(Test).configureEach { maxHeapSize = \"256m\" }";
        assertEquals(List.of("keep later invocations", "keep the shared heap", "select policy experiments separately"),
                coreBatchViolations(shared, core), "Report every violation before running the offline batch");
    }

    private static List<String> coreBatchViolations(String bridge, String core) {
        var violations = new java.util.ArrayList<String>();
        if (!Pattern.compile("\\bmaxHeapSize\\s*=\\s*'512m'").matcher(bridge).find())
            violations.add("declare the worker heap");
        if (!Pattern.compile("\\bfailFast\\s*=\\s*false\\b").matcher(bridge).find())
            violations.add("keep later invocations");
        if (Pattern.compile("\\bmaxHeapSize\\b").matcher(core).find()) violations.add("keep the shared heap");
        if (!core.contains("exclude \"**/OfflineStrategyProfileMatchTest.class\"")
                || !core.contains("exclude \"**/OfflinePerspectiveMatchTest.class\""))
            violations.add("select policy experiments separately");
        return violations;
    }

    @Test void everyApplicationPackageHasExactlyOneNonemptyPrimaryCollection() throws Exception {
        var root = GovernanceProject.locateProjectRoot(); var mapping = new TreeMap<String, String>();
        for (String line : Files.readAllLines(root.resolve("config/gradle-app-collections.properties"))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] pair = line.split("=", -1);
            assertEquals(2, pair.length, "One package has one primary collection");
            assertNull(mapping.put(pair[0], pair[1]), "Duplicate application package ownership");
        }
        var found = new java.util.TreeSet<String>();
        for (var file : GovernanceProject.sources(root)) {
            String path = root.relativize(file.file()).toString().replace('\\', '/');
            if (!path.startsWith("whist-lab-app/app/src/test/java/ro/whistlab/app/") || !path.endsWith("Test.java")) continue;
            found.add(path.substring("whist-lab-app/app/src/test/java/ro/whistlab/app/".length()).split("/")[0]);
        }
        assertEquals(found, mapping.keySet(), "New or obsolete package ownership cannot silently omit or duplicate tests");
        var collections = new java.util.TreeSet<>(mapping.values());
        assertFalse(collections.isEmpty(), "The application collection catalog cannot be empty");
        assertTrue(collections.stream().allMatch(collection -> collection.matches("[a-z][a-z0-9-]*")),
                "Every primary collection has a valid stable identifier");
        String build = Files.readString(root.resolve("whist-lab-app/gradle/app-component-collections.gradle"));
        assertTrue(build.contains("enabled = false") && build.contains("dependsOn collections"), "The original task delegates and does not execute a duplicate population");
        assertTrue(build.contains("if (collection == 'history')") && build.contains("files(base.testClassesDirs, rasterClasses)")
                && build.contains("files(rasterClasses, base.classpath)"), "History owns both state and rendered JVM components");
        assertTrue(build.contains("tasks.named('historyRasterTest', Test).configure")
                && build.contains("dependsOn 'testDebugHistoryComponents'"), "Raster compatibility must delegate to its primary owner");
    }
}
