package atf.tests.governance.documentation.release;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.documentation.release.handoff.PublishedReleasePayload;
import atf.tests.governance.documentation.release.integrity.ReleaseIntegrity;
import atf.tests.governance.support.GovernanceProject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

@AtfComponentTest
class ReleaseIntegrityGovernanceTest {
    @Test void registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation(@TempDir Path work) throws Exception {
        var project = GovernanceProject.locateProjectRoot();
        var folders = ReleaseArtifactCatalog.folders(project);
        AuditedAssertions.assertFalse(folders.isEmpty());
        var restoredArtifacts = Files.createDirectory(work.resolve("artifacts"));
        for (var folder : folders) {
            var canonical = PublishedReleasePayload.canonicalDirectory(project, folder, restoredArtifacts);
            var integrityRoot = canonical.equals(folder) ? project : work;
            AuditedAssertions.assertDoesNotThrow(() -> ReleaseIntegrity.verify(integrityRoot, canonical), folder.toString());
        }
    }
}
