package atf.android.e2e.release.isolation;

import atf.android.AdbClient;
import atf.android.component.AndroidComponentAudit;
import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.util.ArrayDeque;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(AndroidComponentAudit.class)
class ReleaseDeviceHandoffComponentTest {
    private static final String ORIGINAL_USER = "0";
    private static final String TEST_USER = "10";
    private static final String FOREIGN_USER = "11";
    private static final String USER_NAME = "ATFWhist-" + "a".repeat(32);
    private static final String APK_PATH = "/data/app/whist/base.apk";
    private static final String APK_HASH = "b".repeat(64);

    @Test
    void alreadyActiveOwnedUserNeedsOnlyReadCommands(ComponentInputs inputs) throws Exception {
        var device = preparedDevice(TEST_USER, state("RUNNING_UNLOCKED"));
        describe(inputs, device, "The existing disposable user is active and unlocked with the candidate APK.");

        AuditedAssertions.assertEquals(10, activate(device), "The already active owned user is retained.");
        device.assertFinished();
    }

    @Test
    void restoresTheExistingUserOnlyAfterRecheckingItsIdentityAndApk(ComponentInputs inputs) throws Exception {
        var device = preparedDevice(ORIGINAL_USER,
                foreground(ORIGINAL_USER),
                response("Success: user started", "am", "start-user", TEST_USER),
                state("RUNNING_LOCKED"),
                response("Success: user unlocked", "am", "unlock-user", TEST_USER, "!", "!"),
                state("RUNNING_UNLOCKED"),
                foreground(ORIGINAL_USER),
                response("", "am", "switch-user", TEST_USER),
                foreground(TEST_USER));
        describe(inputs, device, "The original user replaced the prepared profile in the foreground. The candidate APK still matches.");

        AuditedAssertions.assertEquals(10, activate(device), "Recovery returns only the named, prepared user to the foreground.");
        device.assertFinished();
    }

    @Test
    void foreignForegroundUserIsRejectedBeforeLookingUpTheProfile(ComponentInputs inputs) {
        var device = new ScriptedDevice(foreground(FOREIGN_USER));
        describe(inputs, device, "A foreign user is already in the foreground.");
        assertRefused(device, "foreign Android user");
    }

    @Test
    void reusedUserIdIsRejectedBeforeReadingOrChangingTheInstallation(ComponentInputs inputs) {
        var device = new ScriptedDevice(foreground(ORIGINAL_USER),
                response("UserInfo{10:Unexpected:13}", "pm", "list", "users"));

        describe(inputs, device, "Android reports the same user ID with a different ownership name.");
        assertRefused(device, "no longer matches the preparation receipt");
    }

    @Test
    void differentInstalledApkBytesAreRejectedBeforeUserRecovery(ComponentInputs inputs) {
        var device = new ScriptedDevice(foreground(ORIGINAL_USER), ownedUser(), packagePath(),
                response("c".repeat(64) + "  " + APK_PATH, "sha256sum", APK_PATH));

        describe(inputs, device, "The owned user has the expected APK path but the installed digest differs.");
        assertRefused(device, "does not have the signed APK");
    }

    @Test
    void foreignUserTakingForegroundDuringVerificationPreventsRecovery(ComponentInputs inputs) {
        var device = preparedDevice(ORIGINAL_USER, foreground(FOREIGN_USER));
        describe(inputs, device, "A foreign user takes the foreground during the read-only verification.");
        assertRefused(device, "foreground user changed before recovery");
    }

    @Test
    void unverifiedUnlockResponseCannotLeadToASwitch(ComponentInputs inputs) {
        var device = preparedDevice(ORIGINAL_USER,
                foreground(ORIGINAL_USER),
                response("Success: user started", "am", "start-user", TEST_USER),
                state("RUNNING_LOCKED"),
                response("Error: user is still locked", "am", "unlock-user", TEST_USER, "!", "!"));

        describe(inputs, device, "The owned user starts, but Android does not confirm unlock.");
        assertRefused(device, "Unable to unlock the prepared Android test user");
    }

    @Test
    void losingTheLeaseBeforeRecoveryPreservesTheOriginalFailureAndSendsNoWrite(ComponentInputs inputs) {
        var leaseFailure = new IllegalStateException("The selected Android device lease changed");
        var device = preparedDevice(ORIGINAL_USER,
                new Step(List.of("shell", "am", "get-current-user"), "", leaseFailure));

        describe(inputs, device, "The existing lease is lost on the final foreground read before recovery.");
        var failure = AuditedAssertions.assertThrows(IllegalStateException.class, () -> activate(device));
        AuditedAssertions.assertTrue(failure == leaseFailure, "The original lease exception reaches the caller unchanged.");
        device.assertFinished();
    }

    private static int activate(AndroidUiDriver.Device device) throws Exception {
        var setup = JsonNodeFactory.instance.objectNode()
                .put("installedPath", APK_PATH)
                .put("requestedApkSha256", APK_HASH);
        var isolation = JsonNodeFactory.instance.objectNode()
                .put("testUserId", 10)
                .put("originalUserId", 0)
                .put("userName", USER_NAME)
                .put("installedPath", APK_PATH)
                .put("installedApkSha256", APK_HASH);
        return ReleaseDeviceHandoff.activatePreparedUser(setup, isolation, device);
    }

    private static void assertRefused(ScriptedDevice device, String message) {
        var failure = AuditedAssertions.assertThrows(IllegalStateException.class, () -> activate(device));
        AuditedAssertions.assertTrue(failure.getMessage().contains(message), "Refusal identifies " + message);
        device.assertFinished();
    }

    private static void describe(ComponentInputs inputs, ScriptedDevice device, String precondition) {
        inputs.add("Setup", precondition);
        inputs.add("Expected ADB commands", String.join("\n", device.steps.stream()
                .map(step -> String.join(" ", step.command())).toList()));
    }

    private static ScriptedDevice preparedDevice(String current, Step... remaining) {
        var device = new ScriptedDevice(foreground(current), ownedUser(), packagePath(),
                response(APK_HASH + "  " + APK_PATH, "sha256sum", APK_PATH));
        device.steps.addAll(List.of(remaining));
        return device;
    }

    private static Step foreground(String user) {
        return response(user, "am", "get-current-user");
    }

    private static Step ownedUser() {
        return response("Users:\n\tUserInfo{0:Owner:13} running\n\tUserInfo{10:" + USER_NAME + ":0}",
                "pm", "list", "users");
    }

    private static Step packagePath() {
        return response("package:" + APK_PATH, "cmd", "package", "path", "--user", TEST_USER,
                ReleaseTestDataBoundary.PACKAGE);
    }

    private static Step state(String state) {
        return response(state, "am", "get-started-user-state", TEST_USER);
    }

    private static Step response(String output, String... arguments) {
        var command = new ArrayDeque<String>(List.of(arguments));
        command.addFirst("shell");
        return new Step(List.copyOf(command), output, null);
    }

    private record Step(List<String> command, String output, IllegalStateException failure) { }

    private static final class ScriptedDevice implements AndroidUiDriver.Device {
        private final ArrayDeque<Step> steps;

        private ScriptedDevice(Step... steps) {
            this.steps = new ArrayDeque<>(List.of(steps));
        }

        @Override
        public AdbClient.Result run(String... arguments) {
            var actual = List.of(arguments);
            AuditedAssertions.assertTrue(!steps.isEmpty(), "The ADB command was expected " + actual);
            var step = steps.removeFirst();
            AuditedAssertions.assertEquals(step.command(), actual, "The ADB command follows the expected order.");
            if (step.failure() != null) throw step.failure();
            return new AdbClient.Result(0, step.output(), actual);
        }

        @Override
        public AdbClient.BinaryResult runBinary(String... arguments) {
            throw new AssertionError("Profile handoff must not capture binary output");
        }

        private void assertFinished() {
            AuditedAssertions.assertTrue(steps.isEmpty(), "All expected ADB commands were observed.");
        }
    }
}
