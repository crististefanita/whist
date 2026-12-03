package atf.tests.governance.source.android;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Java language support does not supply newer Java library methods on Android. */
@AtfComponentTest
class AndroidJavaApiGovernanceTest {
    // ai-lab is a game-core test dependency and is not packaged in the Android application.
    private static final List<String> ANDROID_RUNTIME_MODULES =
            List.of("app", "game-core", "atf-card-table-ui", "card-table-names");

    @Test void androidProductionAvoidsTheJava16StreamTerminal() throws Exception {
        Path root = GovernanceProject.locateProjectRoot().resolve("whist-lab-app");
        List<String> failures = new ArrayList<>();
        List<Path> inventory = new ArrayList<>();
        for (String module : ANDROID_RUNTIME_MODULES) {
            var source = atf.governance.sources.SourceRoot.admit(root, root.resolve(module), "src/main/java", false);
            inventory.addAll(atf.tests.jvm.AtfJavaSourceInventory.files(source.directory()));
        }
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, inventory)) {
            for (var source : context.sources()) for (String call : unsupportedCalls(source.facts()))
                failures.add(source.relativePath() + ": " + call);
        }
        AuditedAssertions.assertEquals(List.of(), failures, "Use Android-supported collectors or explicit iteration; JVM success does not qualify Android APIs");
    }

    @Test void fluentTerminalsAreRejectedAcrossWhitespaceAndLineBreaks() throws Exception {
        for (String call : List.of("values.stream().toList()", "values.stream().map(v -> v).\n toList()")) {
            AuditedAssertions.assertEquals(1, unsupportedCalls("class Example { Object run(java.util.List<String> values) { return " + call + "; } }").size());
        }
    }

    @Test void supportedCollectorsAndTextMentioningTheMethodRemainValid() throws Exception {
        AuditedAssertions.assertEquals(List.of(), unsupportedCalls("class Example { Object run(java.util.List<String> values) { "
                + "// values.stream().toList()\n String note = \"stream.toList()\"; "
                + "return values.stream().collect(java.util.stream.Collectors.toList()); } }"));
        AuditedAssertions.assertEquals(List.of(), unsupportedCalls("class Example { Object run(java.util.List<String> values) { "
                + "return values.stream().collect(Collectors.toList()); } }"));
    }

    @Test void newerCollectionFactoriesAreDesugaredForTheDeclaredMinimumSdk() throws Exception {
        Path project = GovernanceProject.locateProjectRoot().resolve("whist-lab-app");
        Path appBuild = project.resolve("app/build.gradle");
        Path uiBuild = project.resolve("atf-card-table-ui/build.gradle");
        String app = Files.readString(appBuild);
        String ui = Files.readString(uiBuild);
        Pattern factory = Pattern.compile("\\b(?:List|Set|Map)\\s*\\.\\s*(?:of|copyOf)\\s*\\(");
        boolean usesNewCollectionApi = false;
        for (String module : ANDROID_RUNTIME_MODULES) {
            Path sourceRoot = project.resolve(module + "/src/main/java");
            if (!Files.isDirectory(sourceRoot)) continue;
            try (var files = Files.walk(sourceRoot)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                    usesNewCollectionApi |= factory.matcher(Files.readString(file)).find();
                }
            }
        }
        if (!usesNewCollectionApi) return;
        AuditedAssertions.assertTrue(hasCollectionDesugaring(app),
                "App must backport Java collection factories below their platform API level");
        AuditedAssertions.assertTrue(hasCollectionDesugaring(ui),
                "Android UI library lint and instrumentation must use the same backport");
    }

    private static boolean hasCollectionDesugaring(String buildFile) {
        return buildFile.contains("coreLibraryDesugaringEnabled true")
                && buildFile.contains("com.android.tools:desugar_jdk_libs:2.1.5");
    }

    private static List<String> unsupportedCalls(String source) throws Exception {
        return unsupportedCalls(atf.governance.jvm.JavaSourceFacts.parse(source));
    }

    private static List<String> unsupportedCalls(atf.governance.jvm.JavaSourceFacts facts) {
        return atf.governance.jvm.JavaSourceRules.methodInvocations(facts).stream()
                .filter(call -> call.arguments() == 0 && call.name().equals("toList"))
                .filter(call -> !call.receiver().equals("Collectors") && !call.receiver().equals("java.util.stream.Collectors"))
                .map(atf.governance.jvm.JavaSourceRules.MethodCall::expression).toList();
    }
}
