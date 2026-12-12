package atf.tests.execution.recovery;

import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.suite.api.*;

/** Controlled child-JVM fixture; counters independently observe which bodies actually executed. */
final class RecoveryFixture {
    @Suite @SelectClasses({Cases.class}) @IncludeEngines("junit-jupiter") @IncludeTags("component")
    @ConfigurationParameter(key="atf.component.aggregate",value="true")
    @ConfigurationParameter(key="junit.jupiter.extensions.autodetection.enabled",value="true")
    public static class ControlledSuite { }
    @Suite @SelectClasses({InterruptedCases.class}) @IncludeEngines("junit-jupiter") @IncludeTags("component")
    @ConfigurationParameter(key="atf.component.aggregate",value="true")
    @ConfigurationParameter(key="junit.jupiter.extensions.autodetection.enabled",value="true")
    public static class InterruptedSuite { }

    @Suite @SelectClasses({PartiallyDiscoveredCases.class}) @IncludeEngines("junit-jupiter") @IncludeTags("component")
    @ConfigurationParameter(key="atf.component.aggregate",value="true")
    @ConfigurationParameter(key="junit.jupiter.extensions.autodetection.enabled",value="true")
    public static class PartiallyDiscoveredSuite { }

    @Suite @SelectClasses({CompletedTemplateCases.class}) @IncludeEngines("junit-jupiter") @IncludeTags("component")
    @ConfigurationParameter(key="atf.component.aggregate",value="true")
    @ConfigurationParameter(key="junit.jupiter.extensions.autodetection.enabled",value="true")
    public static class CompletedTemplateSuite { }

    @AtfComponentTest @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class CompletedTemplateCases {
        @ParameterizedTest @Order(1) @ValueSource(ints={0,1,2}) void completed(int value) throws Exception {
            Cases.observed("closed-template-"+value);
            AuditedAssertions.assertEquals(value,value,"Comparison from the completed template");
        }

        @Test @Order(2) void interrupted() throws Exception {
            if(!Cases.observed("between-templates")) Runtime.getRuntime().halt(23);
            AuditedAssertions.assertTrue(true,"The interrupted method completes on retry");
        }

        @ParameterizedTest @Order(3) @ValueSource(ints={0,1}) void undiscovered(int value) throws Exception {
            Cases.observed("open-template-"+value);
            AuditedAssertions.assertEquals(value,value,"The open template is discovered on retry");
        }
    }

    @AtfComponentTest @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class PartiallyDiscoveredCases {
        @Test @Order(1) void first() throws Exception { passingStatic(1); }

        @Test @Order(2) void second() throws Exception { passingStatic(2); }

        @Test @Order(3) void third() throws Exception { passingStatic(3); }

        @Test @Order(4) void fourth() throws Exception { passingStatic(4); }

        @Test @Order(5) void fifth() throws Exception { passingStatic(5); }

        @Test @Order(6) void sixth() throws Exception { passingStatic(6); }

        @Test @Order(7) void seventh() throws Exception { passingStatic(7); }

        @Test @Order(8) void failed() throws Exception {
            AuditedAssertions.assertTrue(Cases.observed("partial-fail"),"The failed body needs the second attempt");
        }

        @Test @Order(9) void interrupted() throws Exception {
            if(!Cases.observed("partial-interrupted")) Runtime.getRuntime().halt(23);
            AuditedAssertions.assertTrue(true,"The interrupted body completes during recovery");
        }

        @ParameterizedTest @Order(10) @ValueSource(ints={0,1}) void undiscovered(int value) throws Exception {
            AuditedAssertions.assertTrue(Cases.observed("partial-parameter-"+value),"Runtime discovery reaches both missing identities");
        }

        private static void passingStatic(int index) throws Exception {
            Cases.observed("partial-pass-"+index);
            AuditedAssertions.assertEquals(index,index,"Each sealed static body runs once");
        }
    }

    @AtfComponentTest @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class InterruptedCases {
        @Test @Order(1) void completed() throws Exception { Cases.observed("completed");AuditedAssertions.assertTrue(true,"The completed body survives process interruption"); }

        @Test @Order(2) void interrupted() throws Exception {
            if(!Cases.observed("interrupted")) Runtime.getRuntime().halt(23);
            AuditedAssertions.assertTrue(true,"Only the interrupted body is resumed");
        }

        @Test @Order(3) void pending() throws Exception { Cases.observed("pending");AuditedAssertions.assertTrue(true,"The previously unseen static body executes once"); }
    }
    @AtfComponentTest public static class Cases {
        private static boolean observed(String id) throws Exception {
            Path root=Path.of(System.getProperty("atf.recovery.fixture"));
            Files.writeString(root.resolve(id+".count"),"executed\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            return Files.exists(root.resolve("allow-pass"));
        }

        @Test void alwaysPass() throws Exception { observed("pass");AuditedAssertions.assertEquals("retained value","retained value","The original successful comparison remains unchanged"); }

        @Test void controlledFailure() throws Exception { AuditedAssertions.assertTrue(observed("failure"),"Only the failing fixture changes on retry"); }

        @ParameterizedTest @ValueSource(ints={0,1}) void parameters(int value) throws Exception {
            boolean allowed=observed("parameter-"+value);AuditedAssertions.assertTrue(value==0 || allowed,"Parameter IDs remain distinct even when only one fails");
        }

        @Test void controlledAbort() throws Exception {
            boolean allowed=observed("abort");Assumptions.assumeTrue(allowed,"Controlled aborted invocation");
            AuditedAssertions.assertTrue(allowed,"The resumed invocation has an evaluated body");
        }
        @Nested class Child {
            @Test void nestedPass() throws Exception {observed("nested");AuditedAssertions.assertTrue(true,"Nested identity keeps its original source and comparison");}
        }
    }
    private RecoveryFixture() { }
}
