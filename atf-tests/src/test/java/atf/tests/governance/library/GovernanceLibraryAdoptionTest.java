package atf.tests.governance.library;

import atf.governance.Admission;
import atf.governance.LibraryIdentity;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.publication.PublishedLibrary;
import atf.android.process.CommandProcess;
import atf.testkit.AtfComponentTest;
import atf.tests.documentation.DocumentationGovernance;
import atf.tests.governance.AtfQualityGovernanceSuite;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static atf.testkit.assertions.AuditedAssertions.*;

/** Local admission: a published shared implementation must retain native discovery and local ownership. */
@AtfComponentTest
class GovernanceLibraryAdoptionTest {
    @Test @ExtendWith(GameReportAudit.class)
    void standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar(@TempDir Path temp) throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        Files.writeString(temp.resolve("Probe.java"), """
            import atf.tests.jvm.JavaSourceParser;
            public class Probe {
              public static void main(String[] args) {
                try(var parser = new JavaSourceParser()) {
                  try { parser.parse("class Broken {"); throw new AssertionError("negative missed"); }
                  catch(IllegalArgumentException expected) { }
                  if(parser.parse("class Repaired {}").getTypeDecls().size()!=1) throw new AssertionError("repair failed");
                  System.out.print("PINNED-BRIDGE-PASS");
                }
              }
            }
            """);
        Files.copy(root.resolve("pom.xml"), temp.resolve("pom.xml"));
        Path coreBinary = LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class).location();
        Files.copy(coreBinary, Files.createDirectories(temp.resolve("lib")).resolve(coreBinary.getFileName()));
        Path script = temp.resolve("probe.ps1");
        Files.writeString(script, """
            param($Root,$Work,$Cache)
            $ErrorActionPreference='Stop'
            . (Join-Path $Root 'scripts/AtfStandaloneJava.ps1')
            $classpath=Get-AtfJvmCompilerClasspath -ToolRoot $Root -MavenCache $Cache -Governance
            & javac '-proc:none' '-classpath' $classpath '-sourcepath' (Join-Path $Root 'atf-tests/src/main/java') '-d' $Work (Join-Path $Work 'Probe.java')
            if($LASTEXITCODE -ne 0){throw 'PINNED-BRIDGE-COMPILE'}
            & java '-classpath' ($Work+[IO.Path]::PathSeparator+$classpath) 'Probe'
            if($LASTEXITCODE -ne 0){throw 'PINNED-BRIDGE-EXECUTION'}
            try { Get-AtfJvmCompilerClasspath -ToolRoot $Work -MavenCache $Cache -Governance; throw 'MISSING-PIN-NOT-REJECTED' }
            catch { if($_.ToString() -notmatch 'ATF-COMPILER-DEPS: missing .*atf-governance-kit-'){throw}; Write-Output 'MISSING-PIN-REJECTED' }
            """);
        Path cache = Path.of(ObjectMapper.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        for (int level = 0; level < 7; level++) cache = cache.getParent();
        assertTrue(Files.isDirectory(cache.resolve("com/fasterxml/jackson")), "The compiler uses the actual runtime's pinned parser cache");
        var result = CommandProcess.execute(List.of("pwsh", "-NoProfile", "-File", script.toString(), root.toString(), temp.toString(), cache.toString()),
            Map.of(), Duration.ofSeconds(45), false);
        assertEquals(0, result.exitCode(), result.stderr());
        assertTrue(new String(result.stdout(), java.nio.charset.StandardCharsets.UTF_8).contains("PINNED-BRIDGE-PASS"));
        assertTrue(new String(result.stdout(), java.nio.charset.StandardCharsets.UTF_8).contains("MISSING-PIN-REJECTED"));
    }

    @Test @ExtendWith(GameReportAudit.class)
    void nativeWrapperPreservesSharedDiagnosticsAndAcceptsTheRepair(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("Guide.md"), "# Guide\n\n* noncanonical marker\n");
        var broken = DocumentationGovernance.scanFile(root, "Guide.md", DocumentationGovernance.Rule.STYLE).violations();
        assertEquals("DOC-STYLE-BULLET", broken.getFirst().code()); assertEquals(3, broken.getFirst().line());
        assertEquals(Path.of("Guide.md"), broken.getFirst().file()); assertFalse(broken.getFirst().fix().isBlank());
        Files.writeString(root.resolve("Guide.md"), "# Guide\n\n- canonical marker\n");
        assertTrue(DocumentationGovernance.scanFile(root, "Guide.md", DocumentationGovernance.Rule.STYLE).violations().isEmpty());
    }

    @Test @ExtendWith(GameReportAudit.class)
    void loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        JsonNode record = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).required("governanceLibrary");
        assertEquals(1, record.required("policySchema").asInt());
        assertEquals("atf.api:atf-governance-kit:1.0.0-g1", record.required("coordinate").asText());
        var inputs = new ArrayList<PublishedLibrary.SourceInput>();
        record.required("producerInputFiles").forEach(input -> inputs.add(new PublishedLibrary.SourceInput(
            input.required("path").asText(), input.required("sha256").asText())));
        JsonNode proof = record.required("nativeQualification");
        var descriptor = new PublishedLibrary.Descriptor(record.required("coordinate").asText(), record.required("jar").asText(),
            record.required("pom").asText(), record.required("jarSha256").asText(), record.required("pomSha256").asText(),
            record.required("sourceIncluded").asBoolean(), record.required("producerSourceInputsSha256").asText(), inputs,
            new PublishedLibrary.Qualification(proof.required("tests").asInt(), proof.required("failures").asInt(),
                proof.required("errors").asInt(), proof.required("skipped").asInt()));
        var verified = PublishedLibrary.verify(root, descriptor, LibraryIdentity.loaded(atf.governance.documentation.DocumentationGovernance.class));
        assertEquals(descriptor.coordinate(), verified.coordinate(), "The loaded publication matches the selected coordinate");
        assertEquals(descriptor.producerSourceInputsSha256(), verified.producerInputsSha256(), "The producer manifest remains source-bound");
        JsonNode core = record.required("dependencies").get(0);
        assertEquals("atf.api:atf-core:1.0.0-c5", core.required("coordinate").asText());
        PublishedLibrary.verifyPair(root, new PublishedLibrary.Pair(core.required("coordinate").asText(), core.required("jar").asText(),
            core.required("pom").asText(), core.required("jarSha256").asText(), core.required("pomSha256").asText()),
            LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class));
    }

    @Test void requiredWrappersAreActuallyDiscoveredByTheNativeSuite() {
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(AtfQualityGovernanceSuite.class)).build();
        var plan = LauncherFactory.create().discover(request); var discovered = new java.util.HashSet<String>();
        for (var root : plan.getRoots()) for (var test : plan.getDescendants(root))
            test.getSource().filter(MethodSource.class::isInstance).map(MethodSource.class::cast)
                .ifPresent(source -> discovered.add(source.getClassName()));
        var required = Set.of(GovernanceLibraryAdoptionTest.class.getName(),
            "atf.tests.governance.documentation.DocumentationStyleGovernanceTest",
            "atf.tests.governance.documentation.DocumentationProseGovernanceTest",
            "atf.tests.governance.documentation.DocumentationDiagramGovernanceTest",
            "atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest",
            "atf.tests.governance.documentation.DocumentationAnchorGovernanceTest",
            "atf.tests.governance.documentation.links.DocumentationLinkGovernanceTest");
        Admission.requireRules(required, discovered);
        var missing = new java.util.HashSet<>(discovered); missing.remove(GovernanceLibraryAdoptionTest.class.getName());
        assertTrue(assertThrows(IllegalStateException.class, () -> Admission.requireRules(required, missing))
            .getMessage().contains(GovernanceLibraryAdoptionTest.class.getName()));
    }

    @Test void consumerSourcesCannotShadowTheSharedImplementation() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        try (var parser = new atf.governance.jvm.JavaSourceParser()) {
            for (var input : GovernanceProject.sources(root)) {
                Path file = input.file();
                var name = parser.parse(Files.readString(file)).getPackageName();
                assertFalse(name != null && (name.toString().equals("atf.governance") || name.toString().startsWith("atf.governance.")),
                    () -> "GOV-SHADOW: remove the copied shared implementation from consumer source: " + file);
            }
        }
    }
}
