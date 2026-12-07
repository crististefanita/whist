package atf.android.suites;

import atf.testkit.AtfComponentTest;
import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/** JVM-only Android display, driver, profile isolation, and history contracts. */
@Suite
@SelectPackages({"atf.android.e2e.display", "atf.android.e2e.driver", "atf.android.e2e.records",
        "atf.android.e2e.release.isolation"})
@IncludeClassNamePatterns("^[^$]*ComponentTest$")
@IncludeTags("component")
@ConfigurationParameter(key = TestRunScope.CONFIGURATION_PARAMETER, value = "suite")
@AtfComponentTest
public class AndroidDisplayComponentSuite { }
