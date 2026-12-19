package atf.libraries;

import atf.governance.LibraryIdentity;
import atf.governance.maven.MavenProject;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;
import static org.junit.jupiter.api.Assertions.*;

/** Verifies the pinned Gson runtime and exercises platform library rejection paths with synthetic artifacts. */
@AtfComponentTest
class PlatformLibraryIntegrityTest {
    @TempDir Path root;

    @Test void rejectsChangedJarPomAndParallelSourceWithoutSuppressingTheOriginalFailure() throws Exception {
        for (String artifact : List.of("console", "mock", "test-kit")) {
            prepare(artifact);
            var surface = new PlatformLibrarySurface(root, artifact); surface.inspect();
            Path jar = surface.jar(); byte[] original = Files.readAllBytes(jar);
            Files.writeString(jar, "changed binary");
            AuditedAssertions.assertEquals("LIB-JAR-HASH", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage());
            Files.write(jar, original);
            Path pom = jar.resolveSibling(jar.getFileName().toString().replace(".jar", ".pom"));
            String published = Files.readString(pom); Files.writeString(pom, published + "\n");
            AuditedAssertions.assertEquals("LIB-POM-HASH", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage());
            Files.writeString(pom, published);
            Path shadow = Files.createDirectory(root.resolve("atf-" + artifact));
            AuditedAssertions.assertEquals("LIB-SOURCE-SHADOW", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage());
            Files.delete(shadow); surface.inspect();
        }
    }

    @Test void rejectsUntrustedNativeCatalogAndEmbeddedPomEvenWhenOuterHashesAreUpdated() throws Exception {
        prepare("mock"); var surface = new PlatformLibrarySurface(root, "mock");
        var mapper = new ObjectMapper(); Path file = PlatformLibrarySurface.provenance(root);
        var metadata = mapper.readTree(file.toFile());
        var library = (com.fasterxml.jackson.databind.node.ObjectNode) metadata.path("platformLibraries").path("mock");
        ((com.fasterxml.jackson.databind.node.ObjectNode) library.path("producerInputs"))
                .putArray("nativeTests").addObject().put("path", "../outside.java").put("sha256", "a".repeat(64));
        refreshInputsDigest(library); mapper.writeValue(file.toFile(), metadata);
        AuditedAssertions.assertEquals("LIB-NATIVE-CATALOG", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage());
        prepare("mock"); pack("mock", "<project/>");
        metadata = mapper.readTree(file.toFile()); library = (com.fasterxml.jackson.databind.node.ObjectNode) metadata.path("platformLibraries").path("mock");
        library.put("binarySha256", PlatformLibrarySurface.hash(surface.jar())); mapper.writeValue(file.toFile(), metadata);
        AuditedAssertions.assertEquals("LIB-EMBEDDED-POM", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage());
    }

    @Test void consumerCannotBecomeTheLibrarySourceOrFeedbackOwner() throws Exception {
        for (String field : List.of("sourceOwner", "feedbackOwner")) {
            prepare("mock"); var mapper = new ObjectMapper(); Path file = PlatformLibrarySurface.provenance(root);
            var metadata = mapper.readTree(file.toFile());
            ((com.fasterxml.jackson.databind.node.ObjectNode) metadata.path("platformLibraryOwnership")).put(field, "whist");
            mapper.writeValue(file.toFile(), metadata);
            AuditedAssertions.assertEquals("LIB-OWNERSHIP", AuditedAssertions.assertThrows(IllegalStateException.class,
                    () -> new PlatformLibrarySurface(root, "mock").inspect()).getMessage());
        }
    }

    @Test void provenanceLivesWithLibrariesAndRejectsPlatformDocsPlacement() throws Exception {
        prepare("console");
        Path provenance = PlatformLibrarySurface.provenance(root);
        AuditedAssertions.assertTrue(Files.isRegularFile(provenance), "Library provenance belongs beside the distributed libraries");
        AuditedAssertions.assertFalse(Files.exists(root.resolve("docs/platform/library-provenance.json")),
                "Platform documentation must not retain a second provenance manifest");
        AuditedAssertions.assertFalse(Files.exists(root.resolve("library-provenance.json")),
                "The repository root must not retain a duplicate provenance manifest");
        new PlatformLibrarySurface(root, "console").inspect();
    }

    @Test void rejectsProvenanceStoredOnlyWithPlatformDocs() throws Exception {
        prepare("console");
        Path provenance = PlatformLibrarySurface.provenance(root);
        Path platformDocsCopy = root.resolve("docs/platform/library-provenance.json");
        Files.createDirectories(platformDocsCopy.getParent());
        Files.move(provenance, platformDocsCopy);
        AuditedAssertions.assertEquals("LIB-PROVENANCE-MISSING",
                AuditedAssertions.assertThrows(IllegalStateException.class,
                        () -> new PlatformLibrarySurface(root, "console").inspect()).getMessage());
    }

    @Test void gradleAuditFixturesFollowThePomSelectedTestKitPair() throws Exception {
        Path project = PlatformLibrarySurface.workspace();
        String kitVersion = PlatformLibrarySurface.version(project, "test-kit");
        String reportingVersion = PlatformLibrarySurface.version(project, "reporting");
        Path kitJar = project.resolve("lib/atf-test-kit-" + kitVersion + ".jar");
        Path kitPom = project.resolve("lib/atf-test-kit-" + kitVersion + ".pom");
        Path reportingJar = project.resolve("lib/atf-reporting-" + reportingVersion + ".jar");
        Path reportingPom = project.resolve("lib/atf-reporting-" + reportingVersion + ".pom");
        String build = Files.readString(project.resolve("whist-lab-app/test-audit/build.gradle"));

        AuditedAssertions.assertTrue(Files.isRegularFile(kitJar), "The Maven-selected Test Kit JAR must exist for Gradle fixtures");
        AuditedAssertions.assertTrue(Files.isRegularFile(kitPom), "The Maven-selected Test Kit POM must exist for Gradle fixtures");
        AuditedAssertions.assertTrue(Files.isRegularFile(reportingJar), "The Maven-selected Reporting JAR must exist for Gradle fixtures");
        AuditedAssertions.assertTrue(Files.isRegularFile(reportingPom), "The Maven-selected Reporting POM must exist for Gradle fixtures");
        AuditedAssertions.assertTrue(build.contains("atf.testkit.version") && build.contains("atf.reporting.version"),
                "Gradle must derive both dependency versions from the root Maven POM");
        AuditedAssertions.assertTrue(build.contains("lib/atf-test-kit-${testKitVersion}.jar"), "Gradle must consume the matched JAR");
        AuditedAssertions.assertTrue(build.contains("lib/atf-reporting-${reportingVersion}.jar"), "Gradle must consume the matched Reporting JAR");
        AuditedAssertions.assertFalse(build.contains("reportingPairs"), "Reporting must not be selected by lexical version ordering");
        AuditedAssertions.assertFalse(build.contains("atf-test-kit-1.0.0-k1.jar"), "An old release must not remain pinned");
    }

    @Test void runtimeGsonMatchesTheRootMavenVersion() throws Exception {
        var pom = MavenProject.read(PlatformLibrarySurface.workspace().resolve("pom.xml"));
        String declaredVersion = pom.properties().get("gson.version");
        AuditedAssertions.assertNotNull(declaredVersion, "The root Maven POM declares the Gson version");
        var managedVersions = pom.dependencies(MavenProject.DependencyRegion.MANAGED).stream()
                .filter(dependency -> dependency.groupId().equals("com.google.code.gson") && dependency.artifactId().equals("gson"))
                .map(MavenProject.Dependency::version)
                .toList();
        AuditedAssertions.assertEquals(List.of("${gson.version}"), managedVersions,
                "Maven dependency management uses the shared Gson pin");
        assertRuntimeGsonVersion(declaredVersion);
    }

    @Test void runtimeGsonRejectsADifferentDeclaredVersion() {
        var failure = AuditedAssertions.assertThrows(AssertionFailedError.class, () -> assertRuntimeGsonVersion("0.0.0"));
        AuditedAssertions.assertEquals("0.0.0", failure.getExpected().getValue());
    }

    private static void assertRuntimeGsonVersion(String declaredVersion) throws Exception {
        var source = LibraryIdentity.loaded(Gson.class);
        AuditedAssertions.assertTrue(source.archive(), "Gson loads from a physical Maven JAR");
        try (var archive = new JarFile(source.location().toFile())) {
            var metadata = archive.getJarEntry("META-INF/maven/com.google.code.gson/gson/pom.properties");
            AuditedAssertions.assertNotNull(metadata, "The loaded Gson JAR includes its Maven metadata");
            var artifact = new Properties();
            try (var input = archive.getInputStream(metadata)) {
                artifact.load(input);
            }
            AuditedAssertions.assertEquals(declaredVersion, artifact.getProperty("version"),
                    "The running Gson JAR matches the declared Maven version");
        }
    }

    @Test void onlyExactReviewedCoreSubstitutionsPreserveImmutableLibraryPoms() throws Exception {
        AuditedAssertions.assertTrue(PlatformLibrarySurface.coreVersionAccepted("console", "1.0.0-c3", "1.0.0-c5", "1.0.0-c6"));
        AuditedAssertions.assertTrue(PlatformLibrarySurface.coreVersionAccepted("mock", "1.0.0-m3", "1.0.0-c5", "1.0.0-c6"));
        AuditedAssertions.assertFalse(PlatformLibrarySurface.coreVersionAccepted("console", "1.0.0-c4", "1.0.0-c5", "1.0.0-c6"));
        AuditedAssertions.assertFalse(PlatformLibrarySurface.coreVersionAccepted("console", "1.0.0-c3", "1.0.0-c6", "1.0.0-c5"));
        AuditedAssertions.assertFalse(PlatformLibrarySurface.coreVersionAccepted("mock", "1.0.0-m3", "1.0.0-c5", "1.0.0-c7"));
        AuditedAssertions.assertTrue(PlatformLibrarySurface.coreVersionAccepted("console", "1.0.0-c3", "1.0.0-c6", "1.0.0-c6"));
        prepare("console");
        var surface = new PlatformLibrarySurface(root, "console");
        surface.inspect();
        Path published = root.resolve("lib/atf-console-fixture.pom");
        String original = Files.readString(published);
        int start = original.indexOf("<dependencies>");
        int end = original.indexOf("</dependencies>") + "</dependencies>".length();
        AuditedAssertions.assertTrue(start >= 0 && end > start, "The positive fixture declares a real direct Core edge");
        Files.writeString(published, original.substring(0, start) + original.substring(end));
        AuditedAssertions.assertEquals("LIB-CORE-VERSION", AuditedAssertions.assertThrows(IllegalStateException.class, surface::inspect).getMessage(),
                "A matching version property alone cannot replace the required direct Core dependency");
        Files.writeString(published, original);
        surface.inspect();
    }

    private void prepare(String artifact) throws Exception {
        Files.createDirectories(root.resolve("lib"));
        Files.writeString(root.resolve("pom.xml"), "<project><properties><atf.core.version>fixture</atf.core.version><atf."
                + (artifact.equals("test-kit") ? "testkit" : artifact) + ".version>fixture</atf."
                + (artifact.equals("test-kit") ? "testkit" : artifact) + ".version></properties></project>");
        try (var files = Files.list(root.resolve("lib"))) { for (Path file : files.toList()) Files.delete(file); }
        for (String guide : List.of("README.md", "README.Core.md", "README.Reporting.md", "README.Console.md", "README.Mock.md", "README.TestKit.md"))
            Files.writeString(root.resolve("lib").resolve(guide), "# Library usage\n");
        for (String extension : List.of("jar", "pom")) Files.writeString(root.resolve("lib/atf-core-fixture." + extension), "fixture");
        String pom = "<project><groupId>atf.api</groupId><artifactId>atf-" + artifact
                + "</artifactId><version>fixture</version><properties><atf.core.version>fixture</atf.core.version></properties>"
                + (artifact.equals("test-kit") ? "" : "<dependencies><dependency><groupId>atf.api</groupId><artifactId>atf-core</artifactId><version>fixture</version></dependency></dependencies>")
                + "</project>";
        Path publishedPom = root.resolve("lib/atf-" + artifact + "-fixture.pom"); Files.writeString(publishedPom, pom); pack(artifact, pom);
        var mapper = new ObjectMapper(); var metadata = mapper.createObjectNode(); var library = metadata.putObject("platformLibraries").putObject(artifact);
        metadata.putObject("platformLibraryOwnership").put("sourceOwner", "atf_j0").put("feedbackOwner", "atf_j0")
                .put("feedbackRegistry", "atf_j0/docs/feedback/README.md").put("contract", "lib/README.md");
        library.put("coordinate", "atf.api:atf-" + artifact + ":fixture");
        library.put("binarySha256", PlatformLibrarySurface.hash(root.resolve("lib/atf-" + artifact + "-fixture.jar")));
        library.put("publishedPomSha256", PlatformLibrarySurface.hash(publishedPom));
        var inputs = library.putObject("producerInputs"); inputs.put("files", 1); inputs.put("sha256", "a".repeat(64));
        inputs.putArray("nativeTests").addObject().put("path", "src/test/java/NativeTest.java").put("sha256", "b".repeat(64));
        refreshInputsDigest(library);
        Path provenance = PlatformLibrarySurface.provenance(root);
        Files.createDirectories(provenance.getParent());
        mapper.writeValue(provenance.toFile(), metadata);
    }

    private void pack(String artifact, String pom) throws Exception {
        try (var archive = new JarOutputStream(Files.newOutputStream(root.resolve("lib/atf-" + artifact + "-fixture.jar")))) {
            archive.putNextEntry(new JarEntry("META-INF/maven/atf.api/atf-" + artifact + "/pom.xml")); archive.write(pom.getBytes(java.nio.charset.StandardCharsets.UTF_8)); archive.closeEntry();
            archive.putNextEntry(new JarEntry((artifact.equals("test-kit") ? "atf/testkit/assertions/RecordedAssertions" : "atf/" + artifact + "/" + (artifact.equals("console") ? "AtfConsoleReporter" : "AtfMockTransport")) + ".class"));
            archive.write(new byte[]{1}); archive.closeEntry();
        }
    }

    private static void refreshInputsDigest(com.fasterxml.jackson.databind.node.ObjectNode library) throws Exception {
        library.put("producerInputsSha256", java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                .digest(library.path("producerInputs").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8))));
    }
}
