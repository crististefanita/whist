package atf.tests.browser.toolchain;

import atf.android.evidence.component.ComponentInputs;
import atf.android.process.CommandProcess;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class BrowserToolchainComponentTest {
    @Test void javaAndMavenVersionsPrecedeBrowserPreparation(ComponentInputs inputs) throws Exception {
        var observed = fixture("ready", inputs);
        assertEquals(2, observed.path("rows").size());
        var project = GovernanceProject.locateProjectRoot();
        String sourceParts = List.of("AtfBrowserToolchain.ps1", "AtfLauncherCapabilities.ps1").stream()
                .map(name -> name + "=" + fileSha(project.resolve("scripts/" + name))).collect(java.util.stream.Collectors.joining("\n"));
        String source = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(sourceParts.getBytes(StandardCharsets.UTF_8)));
        for(var row:observed.path("rows")) {
            assertEquals(source,row.path("sourceSha256").asText(),"The receipt identifies the actually consumed preflight implementation");
            assertEquals(4,row.path("capabilities").size());
            assertEquals(List.of("resolve:java","resolve:javac","resolve:jar","resolve:mvn","probe:java","probe:javac","probe:jar","probe:mvn"),new ObjectMapper().convertValue(row.path("events"),List.class),"All tools are resolved before the version probes");
            assertEquals("RUNTIME_VERSION",row.path("capabilities").get(3).path("kind").asText());
        }
        assertEquals(3,observed.path("bindings").size());
        for(var binding:observed.path("bindings"))assertTrue(binding.path("preflightBeforePreparation").asBoolean(),binding.path("name").asText());
        var deferred=observed.path("deferredProbe");
        assertEquals(0,deferred.path("exitCode").asInt(-1));
        assertTrue(deferred.path("output").asText().contains("version output"));
        assertEquals(List.of("start","read","read","wait:250","wait:250","wait:250","wait:250","dispose"),
                new ObjectMapper().convertValue(deferred.path("events"),List.class),
                "A pending default probe waits for process exit and keeps both streams");
    }

    @Test void missingOldAliasAndInterruptedToolsCannotPassOrMaskOriginalCauses(ComponentInputs inputs) throws Exception {
        var observed=fixture("failures",inputs);
        assertEquals(14,observed.path("rows").size(),"Four missing tools, four bad capabilities and six process failures");
        for(var row:observed.path("rows")) {
            assertTrue(row.path("refused").asBoolean(),row.path("name").asText());
            if(row.has("sourceBound"))assertTrue(row.path("sourceBound").asBoolean(),"Source-bound availability diagnostic");
            if(row.has("disposedOnce"))assertTrue(row.path("disposedOnce").asBoolean(),"One disposal on every process failure");
            assertFalse(row.path("cause").asText().isBlank(),"Original refusal and nested causes remain visible");
        }
    }

    private static JsonNode fixture(String selection,ComponentInputs inputs) throws Exception {
        var root=GovernanceProject.locateProjectRoot();
        inputs.add("Precondition","Controlled process exits, deferred completion, explicit timeout and cleanup. Read the actual browser launcher order without starting a browser or device.");
        var result=CommandProcess.execute(List.of("pwsh","-NoProfile","-File",root.resolve("atf-tests/src/test/resources/toolchain/browser-toolchain-contract.ps1").toString(),"-Root",root.toString(),"-Case",selection),root,Map.of(),true);
        String output=new String(result.stdout(),StandardCharsets.UTF_8);
        inputs.add("Original controlled process output",output+"\nSTDERR\n"+result.stderr());
        assertEquals(0,result.exitCode(),"PowerShell contract completed: "+output);
        var observed=new ObjectMapper().readTree(output);assertEquals("PASS",observed.path("status").asText());return observed;
    }

    private static String fileSha(java.nio.file.Path path) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path))); }
        catch (java.io.IOException | java.security.NoSuchAlgorithmException failure) { throw new IllegalStateException(failure); }
    }
}
