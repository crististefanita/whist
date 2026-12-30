package atf.tests.suites;

import atf.testkit.AtfUnitTest;
import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.*;
import ro.cardtable.testing.browser.reporting.BrowserEvidenceShapeUnitTest;
import ro.cardtable.testing.browser.reporting.BrowserFlowBudgetUnitTest;

/** Primary unit gate; focused suites are declared separately in the suite catalogue. */
@Suite
@SelectPackages({"atf.tests", "atf.libraries"})
@SelectClasses({BrowserFlowBudgetUnitTest.class, BrowserEvidenceShapeUnitTest.class})
@IncludeClassNamePatterns("^[^$]+$")
@IncludeTags("unit")
@IncludeEngines("junit-jupiter")
@ConfigurationParameter(key = TestRunScope.CONFIGURATION_PARAMETER, value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
@AtfUnitTest
public class AtfUnitSuite { }
