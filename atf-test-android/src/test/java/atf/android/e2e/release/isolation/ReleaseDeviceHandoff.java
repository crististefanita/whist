package atf.android.e2e.release.isolation;

import atf.android.e2e.driver.AndroidUiDriver;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.util.OptionalInt;
import java.util.regex.Pattern;

/** Revalidates the prepared profile when the signed test JVM takes over the leased device. */
public final class ReleaseDeviceHandoff {
    private static final int MAX_STATE_OBSERVATIONS = 120;
    private static final Pattern APK_PATH = Pattern.compile("/[A-Za-z0-9._/+@=~-]+\\.apk");

    public static OptionalInt activate(Path run, JsonNode setup, String configuredSerial,
                                       AndroidUiDriver.Device device) throws Exception {
        if (configuredSerial == null || configuredSerial.isBlank()
                || !configuredSerial.equals(setup.path("serial").asText()))
            throw new IllegalStateException("Different configured Android serial");
        JsonNode isolation = ReleaseTestDataBoundary.verifiedDisposableUser(run, setup);
        if (isolation == null) return OptionalInt.empty();
        return OptionalInt.of(activatePreparedUser(setup, isolation, device));
    }

    static int activatePreparedUser(JsonNode setup, JsonNode isolation, AndroidUiDriver.Device device)
            throws Exception {
        int testUser = isolation.path("testUserId").asInt();
        String user = Integer.toString(testUser);
        String original = isolation.path("originalUserId").asText();
        String current = shell(device, "am", "get-current-user");
        if (!(current.equals(user) || current.equals(original)))
            throw new IllegalStateException("A foreign Android user is active: " + current);

        String name = isolation.path("userName").asText();
        if (!name.matches("ATFWhist-[0-9a-f]{32}"))
            throw new IllegalStateException("The prepared Android user has no valid ownership name");
        Pattern owned = Pattern.compile("UserInfo\\{" + user + ":" + name + ":[0-9a-fA-F]+}");
        if (!owned.matcher(shell(device, "pm", "list", "users")).find())
            throw new IllegalStateException("The Android user no longer matches the preparation receipt");

        String path = setup.path("installedPath").asText();
        String sha256 = setup.path("requestedApkSha256").asText();
        if (!APK_PATH.matcher(path).matches() || !path.equals(isolation.path("installedPath").asText())
                || !sha256.matches("[0-9a-f]{64}") || !sha256.equals(isolation.path("installedApkSha256").asText())
                || !("package:" + path).equals(shell(device, "cmd", "package", "path", "--user", user,
                        ReleaseTestDataBoundary.PACKAGE))
                || !sha256.equals(shell(device, "sha256sum", path).split("\\s+", 2)[0]))
            throw new IllegalStateException("The prepared Android user does not have the signed APK from this run");

        if (current.equals(original)) {
            recover(device, user, original);
            System.out.println("Reactivated prepared Android test user " + user + " on the existing device.");
        } else if (!"RUNNING_UNLOCKED".equals(userState(device, user))) {
            throw new IllegalStateException("The foreground Android test user is locked");
        }
        return testUser;
    }

    private static void recover(AndroidUiDriver.Device device, String user, String original) throws Exception {
        if (!original.equals(shell(device, "am", "get-current-user")))
            throw new IllegalStateException("The Android foreground user changed before recovery");
        shell(device, "am", "start-user", user);
        awaitUnlocked(device, user);
        if (!original.equals(shell(device, "am", "get-current-user")))
            throw new IllegalStateException("The Android foreground user changed during recovery");
        shell(device, "am", "switch-user", user);
        for (int observation = 0; observation < MAX_STATE_OBSERVATIONS; observation++) {
            String active = shell(device, "am", "get-current-user");
            if (user.equals(active)) return;
            if (!original.equals(active))
                throw new IllegalStateException("A foreign Android user became active during recovery");
            Thread.sleep(250);
        }
        throw new IllegalStateException("The prepared Android user did not return to the foreground");
    }

    private static void awaitUnlocked(AndroidUiDriver.Device device, String user) throws Exception {
        boolean unlockRequested = false;
        for (int observation = 0; observation < MAX_STATE_OBSERVATIONS; observation++) {
            String state = userState(device, user);
            if ("RUNNING_UNLOCKED".equals(state)) return;
            if (!state.equals("BOOTING") && !state.equals("RUNNING_LOCKED") && !state.equals("RUNNING_UNLOCKING"))
                throw new IllegalStateException("Unexpected prepared Android user state: " + state);
            if ("RUNNING_LOCKED".equals(state) && !unlockRequested) {
                String result = shell(device, "am", "unlock-user", user, "!", "!");
                if (!result.equals("Success: user unlocked"))
                    throw new IllegalStateException("Unable to unlock the prepared Android test user: " + result);
                unlockRequested = true;
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("The prepared Android user did not unlock after restart");
    }

    private static String userState(AndroidUiDriver.Device device, String user) throws Exception {
        return shell(device, "am", "get-started-user-state", user);
    }

    private static String shell(AndroidUiDriver.Device device, String... arguments) throws Exception {
        String[] command = new String[arguments.length + 1];
        command[0] = "shell";
        System.arraycopy(arguments, 0, command, 1, arguments.length);
        var result = device.run(command);
        result.requireSuccess();
        return result.output().strip();
    }

    private ReleaseDeviceHandoff() { }
}
