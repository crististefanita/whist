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
        String version = atf.governance.maven.MavenProject.read(root.resolve("pom.xml")).properties().get("atf.governancekit.version");
        assertNotNull(version, "The project declares its exact shared-library version");
        assertEquals("atf.api:atf-governance-kit:" + version, record.required("coordinate").asText());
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
        String coreVersion = atf.governance.maven.MavenProject.read(root.resolve("pom.xml")).properties().get("atf.core.version");
        assertNotNull(coreVersion, "The project declares its exact Core dependency");
        assertEquals("atf.api:atf-core:" + coreVersion, core.required("coordinate").asText());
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

    @Test @ExtendWith(GameReportAudit.class)
    void consumerSourcesCannotShadowTheSharedImplementation() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        var files = GovernanceProject.sources(root).stream().map(input -> input.file()).toList();
        long started = System.nanoTime();
        long heapBefore = java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, files)) {
            assertEquals(1, context.taskCount(), "The admitted source population uses one compiler task. Files=" + files.size() + "; compilerTasks=" + context.taskCount()
                    + "; elapsedNanos=" + (System.nanoTime() - started) + "; heapUsedBefore=" + heapBefore
                    + "; heapUsedAfter=" + java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()
                    + "; same authored inventory; observations carry no speed or memory threshold");
            var findings = atf.governance.ownership.LegacyImplementationRules.inspect(context, sourceOwnershipProfile());
            assertTrue(findings.isEmpty(), () -> findings.toString());
        }
    }

    @Test @ExtendWith(GameReportAudit.class)
    void renamedLegacyCopiesAreRejectedAndRepairRestoresSharedOwnership(@TempDir Path root,
            atf.android.evidence.component.ComponentInputs inputs) throws Exception {
        Path file = Files.createDirectories(root.resolve("src/main/java/relocated")).resolve("DocumentationStyleRules.java");
        Files.writeString(file, "package relocated; class DocumentationStyleRules {}");
        var broken = ownershipFindings(root, List.of(file));
        inputs.add("Injected ownership defect", "The former shared engine was copied into a different package");
        assertTrue(broken.stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-TYPE")), broken.toString());
        Files.writeString(file, "package relocated; class ProjectPolicy { String localOwner() { return \"Whist\"; } }");
        assertTrue(ownershipFindings(root, List.of(file)).isEmpty(), "Removing the copied engine restores project policy ownership");
        inputs.add("Repaired ownership", "Only a targeted local policy remains; the shared rule implementation is not copied");
        Path facadeFile = root.resolve("atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java");
        Files.createDirectories(facadeFile.getParent());
        Files.writeString(facadeFile, "package atf.tests.documentation; class DocumentationInventory {}");
        var undelegated = ownershipFindings(root, List.of(facadeFile));
        assertTrue(undelegated.stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-FACADE")), undelegated.toString());
        Files.writeString(facadeFile, "package atf.tests.documentation; class DocumentationInventory { "
                + "Object admit(java.nio.file.Path root) throws java.io.IOException { "
                + "return atf.governance.ProjectScope.required(root, java.util.List.of(\"README.md\")); } }");
        assertTrue(ownershipFindings(root, List.of(facadeFile)).isEmpty(),
                "A declared facade must invoke its actual shared admission target");
        inputs.add("Facade rejection and repair", "The declared document facade without delegation fails; a real shared API call repairs it");
    }

    private static List<atf.governance.ownership.LegacyImplementationRules.Finding> ownershipFindings(Path root, List<Path> files) throws Exception {
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, files)) {
            return atf.governance.ownership.LegacyImplementationRules.inspect(context, sourceOwnershipProfile());
        }
    }

    private static atf.governance.ownership.LegacyImplementationRules.Profile sourceOwnershipProfile() {
        return atf.governance.ownership.LegacyImplementationRules.Profile.consumer(List.of(
            facade("atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java", "atf.tests.quality.NativeQualityReports", "atf.governance.reports.NativeAnalyzerDocument"),
            facade("atf-tests/src/main/java/atf/tests/jvm/JavaSourceParser.java", "atf.tests.jvm.JavaSourceParser", "atf.governance.jvm.JavaSourceParser"),
            facade("atf-tests/src/main/java/atf/tests/jvm/JavaMethodSpacing.java", "atf.tests.jvm.JavaMethodSpacing", "atf.governance.jvm.JavaDeclarationSpacing"),
            facade("atf-tests/src/main/java/atf/tests/jvm/SourceQualityRules.java", "atf.tests.jvm.SourceQualityRules", "atf.governance.jvm.JavaSourceRules"),
            facade("atf-tests/src/main/java/atf/tests/jvm/PackageCohesionRules.java", "atf.tests.jvm.PackageCohesionRules", "atf.governance.packages.PackageCohesionRules"),
            facade("atf-tests/src/main/java/atf/tests/jvm/AtfJavaSourceInventory.java", "atf.tests.jvm.AtfJavaSourceInventory", "atf.governance.sources.SourceInventory"),
            facade("atf-tests/src/main/java/atf/tests/jvm/JvmSourceInventory.java", "atf.tests.jvm.JvmSourceInventory", "atf.governance.sources.SourceInventory"),
            facade("atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java", "atf.tests.governance.source.JavaTestDeclarations", "atf.governance.jvm.JavaTestDeclarations"),
            facade("atf-tests/src/test/java/atf/tests/governance/source/TestLayerRules.java", "atf.tests.governance.source.TestLayerRules", "atf.governance.jvm.JavaTestDeclarations"),
            facade("atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java", "atf.tests.documentation.DocumentationGovernance", "atf.governance.documentation.DocumentationGovernance"),
            facade("atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java", "atf.tests.documentation.DocumentationInventory", "atf.governance.ProjectScope"),
            facade("atf-tests/src/main/java/atf/tests/documentation/links/DocumentationLocalLinks.java", "atf.tests.documentation.links.DocumentationLocalLinks", "atf.governance.documentation.links.DocumentationLocalLinks"),
            facade("atf-tests/src/main/java/atf/tests/documentation/ownership/DocumentationOwnershipRules.java", "atf.tests.documentation.ownership.DocumentationOwnershipRules", "atf.governance.documentation.profiled.DocumentationOwnerRegistry"),
            facade("atf-tests/src/main/java/atf/tests/documentation/policy/FeedbackIndexRules.java", "atf.tests.documentation.policy.FeedbackIndexRules", "atf.governance.documentation.profiled.FeedbackTableRules"),
            new atf.governance.ownership.LegacyImplementationRules.Facade(
                    Path.of("atf-tests/src/main/java/atf/tests/quality/QualityXml.java"), "atf.tests.quality.QualityXml",
                    Set.of("atf.governance.xml.XmlDocuments", "atf.governance.reports.NativeXmlReports"))
        ));
    }

    private static atf.governance.ownership.LegacyImplementationRules.Facade facade(String file, String name, String target) {
        return new atf.governance.ownership.LegacyImplementationRules.Facade(Path.of(file), name, Set.of(target));
    }

}
