package atf.tests.governance.source.quality;

import atf.testkit.AtfUnitTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.quality.StaticQualityPolicy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@AtfUnitTest
class StaticQualityPolicyUnitTest {
    @Test
    void mutationsCannotDisableOrReplaceTheReviewedProducers(@TempDir Path fixture) throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        for (String file : List.of("pom.xml", "atf-tests/pom.xml", "config/quality/pmd.xml", "config/quality/checkstyle.xml")) {
            Path destination = fixture.resolve(file);
            Files.createDirectories(destination.getParent());
            Files.copy(root.resolve(file), destination);
        }
        String original = Files.readString(fixture.resolve("pom.xml"));
        for (String invalid : List.of(
                original.replace("<version>4.10.5.0</version>", "<version>LATEST</version>"),
                original.replace("<version>14.5.0</version>", "<version>RELEASE</version>"),
                original.replace("<skipPmdError>false</skipPmdError>", "<skipPmdError>true</skipPmdError>"),
                original.replace("<effort>Max</effort>", "<effort>Max</effort><excludeFilterFile>all.xml</excludeFilterFile>"),
                original.replace("<skipEmptyReport>false</skipEmptyReport>", "<skipEmptyReport>true</skipEmptyReport>"),
                original.replace("<minimumTokens>100</minimumTokens>", "<minimumTokens>1000</minimumTokens>"),
                original.replace("<maxHeap>768</maxHeap>", "<maxHeap>99999</maxHeap>"),
                original.replace("<ignoreIdentifiers>false</ignoreIdentifiers>", "<ignoreIdentifiers>true</ignoreIdentifiers>"),
                original.replace("<id>quality-audit</id>", "<id>quality-audit</id><activation><activeByDefault>true</activeByDefault></activation>"),
                original.replace("</profiles>", "<profile><id>quality-audit</id></profile></profiles>"),
                original.replace("<groupId>com.github.spotbugs</groupId>", "<groupId>foreign.owner</groupId>"))) {
            Files.writeString(fixture.resolve("pom.xml"), invalid);
            assertFalse(StaticQualityPolicy.inspect(fixture).isEmpty());
            Files.writeString(fixture.resolve("pom.xml"), original);
            assertEquals(List.of(), StaticQualityPolicy.inspect(fixture));
        }
        String checks = Files.readString(fixture.resolve("config/quality/checkstyle.xml"));
        Files.writeString(fixture.resolve("config/quality/checkstyle.xml"), checks.replace("<module name=\"NeedBraces\"/>", ""));
        assertFalse(StaticQualityPolicy.inspect(fixture).isEmpty());
        Files.writeString(fixture.resolve("config/quality/checkstyle.xml"), checks);
        String pmd = Files.readString(fixture.resolve("config/quality/pmd.xml"));
        Files.writeString(fixture.resolve("config/quality/pmd.xml"), pmd.replace("<rule ref=\"category/java/multithreading.xml\"/>", ""));
        assertFalse(StaticQualityPolicy.inspect(fixture).isEmpty());
    }
}
