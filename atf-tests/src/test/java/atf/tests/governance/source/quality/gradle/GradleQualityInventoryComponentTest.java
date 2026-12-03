package atf.tests.governance.source.quality.gradle;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.quality.gradle.GradleQualityInventory;
import atf.tests.reporting.GameReportAudit;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class GradleQualityInventoryComponentTest {
    private static final String HEADER = "module\tscope\ttask\tkind\tpath";
    private static final String DEBUG = "compileDebugJavaWithJavac";
    private static final String RELEASE = "compileReleaseJavaWithJavac";

    @Test
    void inventoriesVariantBytecodeSeparatelyAndMergesOnlyAuthoredSourceMembership(@TempDir Path temp, ComponentInputs inputs)
            throws Exception {
        var fixture = prepare(temp);
        inputs.add("Compiler inputs", "Two authentic javac outputs with variant-specific definitions of Variant, a shared Round.java, and generated code");
        var units = GradleQualityInventory.read(fixture.checkout, fixture.build, fixture.write(fixture.rows));
        AuditedAssertions.assertEquals(List.of(DEBUG, RELEASE), units.stream().map(GradleQualityInventory.Compilation::task).toList(),
                "Debug and release require separate bytecode analyses even when their binary names match");
        AuditedAssertions.assertEquals(List.of(fixture.debugClasses.toString()), units.getFirst().classes(), "Debug output is its own directory");
        AuditedAssertions.assertEquals(List.of(fixture.releaseClasses.toString()), units.getLast().classes(), "Release output is its own directory");
        var authored = units.stream().flatMap(unit -> unit.sources().stream()).distinct().toList();
        AuditedAssertions.assertEquals(List.of(fixture.common.toString(), fixture.debug.toString(), fixture.release.toString()), authored,
                "The common source is counted once, both authored variants are covered and generated code stays separate");
        AuditedAssertions.assertEquals(List.of(fixture.generated.toString()), units.getFirst().generated(), "Preserve the compiler's generated-input evidence");
    }

    @Test
    void rejectsMissingAuthoredInputsAndBorrowedBytecode(@TempDir Path temp, ComponentInputs inputs) throws Exception {
        var fixture = prepare(temp);
        inputs.add("Negative controls", "Drop a release source, drop the shared source from one variant, reuse debug bytecode as release, attribute output to another Gradle owner");
        var incomplete = fixture.rows.stream().filter(row -> !row.endsWith("\t" + fixture.release)).toList();
        assertRejected(fixture, incomplete, "QUALITY-GRADLE-COVERAGE");
        String missingCommon = row(RELEASE, "source", fixture.common);
        assertRejected(fixture, fixture.rows.stream().filter(row -> !row.equals(missingCommon)).toList(), "QUALITY-GRADLE-COVERAGE");
        assertRejected(fixture, fixture.replacing(row(RELEASE, "classes", fixture.releaseClasses),
                row(RELEASE, "classes", fixture.debugClasses)), "QUALITY-GRADLE-DUPLICATE");
        var foreignClasses = compile(fixture.build.resolve("projects/other/classes"), fixture.common);
        assertRejected(fixture, fixture.replacing(row(RELEASE, "classes", fixture.releaseClasses),
                row(RELEASE, "classes", foreignClasses)), "QUALITY-GRADLE-CLASSES");
        AuditedAssertions.assertEquals(2, GradleQualityInventory.read(fixture.checkout, fixture.build, fixture.write(fixture.rows)).size(),
                "Both authentic outputs remain admissible after the negative controls");
    }

    @Test
    void rejectsMisclassifiedOrForeignSources(@TempDir Path temp, ComponentInputs inputs) throws Exception {
        var fixture = prepare(temp);
        inputs.add("Negative controls", "A Maven-owned source, a production source labeled as a test, and a duplicate compiler input");
        assertRejected(fixture, fixture.replacing(row(DEBUG, "source", fixture.debug), row(DEBUG, "source", fixture.maven)),
                "QUALITY-GRADLE-SOURCE");
        var asTest = fixture.replacing(row(DEBUG, "source", fixture.debug), row(DEBUG, "source", fixture.debug)
                .replace("\tproduction\t", "\ttest\t"));
        assertRejected(fixture, asTest, "QUALITY-GRADLE-SCOPE");
        var duplicate = new ArrayList<>(fixture.rows);
        duplicate.add(row(DEBUG, "source", fixture.common));
        assertRejected(fixture, duplicate, "QUALITY-GRADLE-DUPLICATE");
    }

    @Test
    void rejectsMissingAndEmptyRequiredAuthoredRootsThenAcceptsRepair(@TempDir Path temp, ComponentInputs inputs) throws Exception {
        var fixture = prepare(temp);
        inputs.add("Required source roots", "Remove the only release source, then its directory, and restore the exact source bytes");
        byte[] source = Files.readAllBytes(fixture.release);
        Files.delete(fixture.release);
        assertRejected(fixture, fixture.rows, "QUALITY-GRADLE-COVERAGE");
        Files.delete(fixture.release.getParent());
        AuditedAssertions.assertThrows(IOException.class,
                () -> GradleQualityInventory.read(fixture.checkout, fixture.build, fixture.write(fixture.rows)),
                "A missing mandatory authored directory cannot become an optional empty inventory");
        Files.createDirectories(fixture.release.getParent());
        Files.write(fixture.release, source);
        AuditedAssertions.assertEquals(2, GradleQualityInventory.read(fixture.checkout, fixture.build, fixture.write(fixture.rows)).size(),
                "Restoring the original authored source repairs both compiler inventories");
    }

    private static Fixture prepare(Path temp) throws IOException {
        Path checkout = Files.createDirectory(temp.resolve("snapshot"));
        Path build = Files.createDirectory(temp.resolve("gradle-output"));
        Path app = checkout.resolve("whist-lab-app/app/src");
        Path common = source(app.resolve("main/java/Round.java"), "class Round { }");
        Path debug = source(app.resolve("debug/java/Variant.java"), "class Variant { int number() { return 1; } }");
        Path release = source(app.resolve("release/java/Variant.java"), "class Variant { int number() { return 2; } }");
        Path generated = source(build.resolve("projects/app/generated/Generated.java"), "class Generated { }");
        Path maven = source(checkout.resolve("atf-ui-browser/src/test/java/Maven.java"), "class Maven { }");
        Path config = Files.createDirectories(checkout.resolve("config"));
        Files.writeString(config.resolve("atf-governance-policy.json"), """
                {"additionalSourceRoots":[
                  {"module":"whist-lab-app/app","path":"whist-lab-app/app/src/main/java","test":false},
                  {"module":"whist-lab-app/app","path":"whist-lab-app/app/src/debug/java","test":false},
                  {"module":"whist-lab-app/app","path":"whist-lab-app/app/src/release/java","test":false},
                  {"module":"atf-ui-browser","path":"atf-ui-browser/src/test/java","test":true}]}
                """);
        Path debugClasses = compile(build.resolve("projects/app/debug/classes"), common, debug, generated);
        Path releaseClasses = compile(build.resolve("projects/app/release/classes"), common, release);
        var rows = List.of(row(DEBUG, "source", common), row(DEBUG, "source", debug), row(DEBUG, "classes", debugClasses),
                row(DEBUG, "generated", generated), row(RELEASE, "source", common), row(RELEASE, "source", release),
                row(RELEASE, "classes", releaseClasses));
        return new Fixture(checkout, build, temp.resolve("inventory.tsv"), common, debug, release, generated, maven,
                debugClasses, releaseClasses, rows);
    }

    private static Path source(Path file, String source) throws IOException {
        Files.createDirectories(file.getParent());
        return Files.writeString(file, source);
    }

    private static Path compile(Path output, Path... sources) throws IOException {
        Files.createDirectories(output);
        var arguments = new ArrayList<>(List.of("-proc:none", "-d", output.toString()));
        for (Path source : sources) {
            arguments.add(source.toString());
        }
        var compiler = ToolProvider.getSystemJavaCompiler();
        AuditedAssertions.assertEquals(0, compiler.run(null, null, null, arguments.toArray(String[]::new)), "The fixture must emit real bytecode");
        return output;
    }

    private static String row(String task, String kind, Path file) {
        return String.join("\t", ":app", "production", ":app:" + task, kind, file.toString());
    }

    private static void assertRejected(Fixture fixture, List<String> rows, String diagnostic) throws IOException {
        Path inventory = fixture.write(rows);
        var rejected = AuditedAssertions.assertThrows(IOException.class,
                () -> GradleQualityInventory.read(fixture.checkout, fixture.build, inventory));
        AuditedAssertions.assertTrue(rejected.getMessage().contains(diagnostic), "Inventory rejection identifies " + diagnostic);
    }

    private record Fixture(Path checkout, Path build, Path inventory, Path common, Path debug, Path release, Path generated,
                           Path maven, Path debugClasses, Path releaseClasses, List<String> rows) {
        private Path write(List<String> content) throws IOException {
            var lines = new ArrayList<>(List.of(HEADER));
            lines.addAll(content);
            return Files.write(inventory, lines);
        }

        private List<String> replacing(String original, String replacement) {
            return rows.stream().map(row -> row.equals(original) ? replacement : row).toList();
        }
    }
}
