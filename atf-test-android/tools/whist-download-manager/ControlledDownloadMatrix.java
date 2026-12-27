package ro.atf.whist.downloadproof;

import android.app.Activity;
import android.app.DownloadManager;
import android.app.Instrumentation;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Base64;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.json.JSONArray;
import org.json.JSONObject;

/** Fixture-only instrumentation. The public release probe does not include this class. */
public final class ControlledDownloadMatrix extends Instrumentation {
    private static final String APK_ASSET = "fixture/WhistLab.apk";
    private static final long REQUEST_ADMISSION_MS = 240_000;
    private static final long WATCHDOG_MS = 60_000;
    private static final long HOLD_WATCHDOG_MS = 30_000;
    private Bundle input;

    private enum Case {
        EXACT_APK("200 OK", "PASS"),
        HTTP_404("404 Not Found", "DOWNLOAD_MANAGER_FAILED_404"),
        TRUNCATION("200 OK", "APK_RESPONSE_LENGTH"),
        INTEGRITY_MISMATCH("200 OK", "APK_RESPONSE_SHA256"),
        SIGNER_REJECTION("200 OK", "PACKAGE_MANAGER_CERTIFICATE_MISMATCH"),
        CONTROLLED_TIMEOUT("200 OK", "DOWNLOAD_MANAGER_DEADLINE");

        final String http;
        final String expectedCause;

        Case(String http, String expectedCause) {
            this.http = http;
            this.expectedCause = expectedCause;
        }
    }

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        input = arguments;
        start();
    }

    @Override public void onStart() {
        var result = new Bundle();
        var report = new JSONObject();
        boolean passed = false;
        try {
            var context = getTargetContext();
            var manager = context.getSystemService(DownloadManager.class);
            var results = new JSONArray();
            report.put("schemaVersion", 1).put("kind", "ANDROID_DOWNLOAD_MANAGER_CONTROLLED_MATRIX")
                    .put("api", Build.VERSION.SDK_INT).put("cases", results);
            require(Build.VERSION.SDK_INT == 28 && manager != null, "EXPECTED_API_28_DOWNLOAD_MANAGER");
            String encoded = input.getString("identity");
            require(encoded != null && encoded.length() < 8192, "EXPECTED_RELEASE_IDENTITY");
            var expected = new JSONObject(new String(Base64.decode(encoded, Base64.NO_WRAP), StandardCharsets.UTF_8));
            long size = expected.getLong("apkBytes");
            String sha = expected.getString("apkSha256");
            String pin = expected.getString("certificateSha256");
            require("ro.whistlab.app".equals(expected.getString("applicationId"))
                    && size > 1 && size <= 100_000_000
                    && sha.matches("[0-9a-f]{64}") && pin.matches("[0-9a-f]{64}"), "EXPECTED_FIXTURE_IDENTITY");
            report.put("identity", new JSONObject().put("applicationId", expected.getString("applicationId"))
                    .put("versionName", expected.getString("versionName")).put("versionCode", expected.getLong("versionCode"))
                    .put("apkBytes", size).put("apkSha256", sha).put("certificateSha256", pin));
            for (Case test : Case.values()) {
                var row = new JSONObject();
                results.put(row);
                try {
                    runCase(context, manager, expected, size, sha, pin, test, row);
                } catch (Exception failure) {
                    row.put("case", test.name()).put("status", "FAIL").put("harnessFailure", DownloadManagerProof.safeFailure(failure));
                }
            }
            passed = true;
            for (int i = 0; i < results.length(); i++) {
                passed &= "PASS".equals(results.getJSONObject(i).getString("status"));
            }
            if (!"PASS".equals(results.getJSONObject(0).getString("status"))) {
                report.put("failure", "LOOPBACK_POSITIVE_CONTROL_FAILED");
            }
        } catch (Exception failure) {
            try { report.put("failure", DownloadManagerProof.safeFailure(failure)); }
            catch (Exception ignored) { result.putString("atfDownloadMatrixReportError", failure.getClass().getSimpleName()); }
        }
        try {
            report.put("status", passed ? "PASS" : "FAIL");
            result.putString("atfDownloadMatrix64", Base64.encodeToString(report.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
        } catch (Exception failure) {
            result.putString("atfDownloadMatrixReportError", DownloadManagerProof.safeFailure(failure));
            passed = false;
        }
        finish(passed ? Activity.RESULT_OK : Activity.RESULT_CANCELED, result);
    }

    private static void runCase(Context context, DownloadManager manager, JSONObject expected, long size, String sha,
            String actualPin, Case test, JSONObject row) throws Exception {
        var transfer = new JSONObject();
        var cleanup = new JSONArray();
        var downloads = new ArrayList<Long>();
        var files = new ArrayList<File>();
        var signer = new JSONObject();
        String pin = test == Case.SIGNER_REJECTION ? alternatePin(actualPin) : actualPin;
        var endpoint = new FixtureEndpoint(context, test, size);
        row.put("case", test.name()).put("expectedCause", test.expectedCause)
                .put("transfer", transfer).put("cleanup", cleanup);
        String cause = "PASS";
        String exceptionType = null;
        String cleanupFailure;
        try (endpoint) {
            try {
                long deadline = test == Case.CONTROLLED_TIMEOUT ? HOLD_WATCHDOG_MS : WATCHDOG_MS;
                File apk = DownloadManagerProof.receive(context, manager, endpoint.url(), size, sha, ".apk",
                        downloads, files, transfer, deadline, REQUEST_ADMISSION_MS, endpoint.requestAt::get);
                row.put("zip", DownloadManagerProof.verifyArchive(apk));
                row.put("packageManager", signer.put("expectedCertificateSha256", pin));
                DownloadManagerProof.verifyPackage(context.getPackageManager(), apk, expected, pin, signer);
            } catch (Exception rejected) {
                cause = DownloadManagerProof.safeFailure(rejected);
                exceptionType = rejected.getClass().getName();
            } finally {
                cleanupFailure = DownloadManagerProof.cleanupDownloads(manager, downloads, files, cleanup);
            }
        }
        JSONObject nativeState = transfer.optJSONObject("downloadManager");
        boolean passed = test.expectedCause.equals(cause) && endpoint.requests.get() > 0
                && endpoint.failure.get() == null && cleanupFailure == null
                && endpoint.bytesWritten == endpoint.framedBytes()
                && downloads.size() == 1 && files.size() == 1 && nativeState != null
                && observationMatches(test, nativeState, transfer, signer, size, sha, actualPin, pin);
        row.put("cause", cause).put("exceptionType", exceptionType).put("cleanupFailure", cleanupFailure)
                .put("fixture", new JSONObject().put("acceptedRequests", endpoint.requests.get())
                        .put("httpStatus", test == Case.CONTROLLED_TIMEOUT ? "UNSENT" : test.http)
                        .put("framedBytes", endpoint.framedBytes()).put("bodyBytesWritten", endpoint.bytesWritten)
                        .put("error", endpoint.failure.get()))
                .put("status", passed ? "PASS" : "FAIL");
    }

    private static boolean observationMatches(Case test, JSONObject state, JSONObject transfer, JSONObject signer,
            long size, String sha, String actualPin, String pin) throws Exception {
        int status = state.getInt("status");
        long count = state.getLong("bytesDownloaded");
        switch (test) {
            case HTTP_404:
                return status == DownloadManager.STATUS_FAILED && state.getInt("reason") == 404;
            case TRUNCATION:
                return status == DownloadManager.STATUS_SUCCESSFUL && count == size - 1
                        && transfer.optLong("destinationBytes", -1) == size - 1;
            case INTEGRITY_MISMATCH:
                return status == DownloadManager.STATUS_SUCCESSFUL && count == size
                        && transfer.optLong("receivedBytes", -1) == size && !sha.equals(transfer.optString("receivedSha256"));
            case CONTROLLED_TIMEOUT:
                return (status == DownloadManager.STATUS_PENDING || status == DownloadManager.STATUS_RUNNING
                        || status == DownloadManager.STATUS_PAUSED) && count == 0
                        && transfer.optLong("fixtureResponseDurationMs", -1) >= HOLD_WATCHDOG_MS;
            case SIGNER_REJECTION:
            case EXACT_APK:
                return status == DownloadManager.STATUS_SUCCESSFUL && count == size
                        && sha.equals(transfer.optString("receivedSha256"))
                        && actualPin.equals(signer.optString("GET_SIGNING_CERTIFICATES"))
                        && actualPin.equals(signer.optString("signingCertificateHistory"))
                        && actualPin.equals(signer.optString("GET_SIGNATURES"))
                        && (test == Case.EXACT_APK ? pin.equals(actualPin) : !pin.equals(actualPin));
            default:
                throw new IOException("UNEXPECTED_FIXTURE_CASE");
        }
    }

    private static String alternatePin(String pin) {
        return pin.substring(0, pin.length() - 1) + (pin.endsWith("0") ? "1" : "0");
    }

    private static void require(boolean valid, String reason) throws IOException {
        if (!valid) throw new IOException(reason);
    }

    private static final class FixtureEndpoint implements AutoCloseable {
        private final ServerSocket server;
        private final Thread worker;
        private final CountDownLatch shutdown = new CountDownLatch(1);
        private final AtomicInteger requests = new AtomicInteger();
        private final AtomicLong requestAt = new AtomicLong(-1);
        private final AtomicReference<String> failure = new AtomicReference<>();
        private final Case test;
        private final long assetSize;
        private volatile long bytesWritten;

        FixtureEndpoint(Context context, Case test, long size) throws IOException {
            this.test = test;
            assetSize = size;
            server = new ServerSocket(0, 4, InetAddress.getByAddress(new byte[]{127, 0, 0, 1}));
            worker = new Thread(() -> serve(context), "atf-download-fixture");
            worker.setDaemon(true);
            worker.start();
        }

        String url() { return "http://127.0.0.1:" + server.getLocalPort() + "/whist-fixture.apk"; }

        long framedBytes() {
            if (test == Case.HTTP_404 || test == Case.CONTROLLED_TIMEOUT) return 0;
            return test == Case.TRUNCATION ? assetSize - 1 : assetSize;
        }

        private void serve(Context context) {
            try (Socket client = server.accept()) {
                client.setSoTimeout(6_000);
                var input = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
                String request = input.readLine();
                require(request != null && request.matches("GET /whist-fixture[.]apk HTTP/1[.][01]"), "UNEXPECTED_FIXTURE_REQUEST");
                for (int i = 0; ; i++) {
                    String header = input.readLine();
                    require(i < 64 && header != null && header.length() < 8192, "INVALID_FIXTURE_REQUEST_HEADERS");
                    if (header.isEmpty()) break;
                }
                requestAt.set(SystemClock.elapsedRealtime());
                requests.incrementAndGet();
                if (test == Case.CONTROLLED_TIMEOUT) {
                    require(shutdown.await(WATCHDOG_MS, TimeUnit.MILLISECONDS), "FIXTURE_HOLD_FAILED");
                    return;
                }
                var output = client.getOutputStream();
                String header = "HTTP/1.1 " + test.http + "\r\nConnection: close\r\nContent-Type: application/vnd.android.package-archive\r\n"
                        + "Content-Length: " + framedBytes() + "\r\n\r\n";
                output.write(header.getBytes(StandardCharsets.US_ASCII));
                if (framedBytes() > 0) {
                    try (var asset = context.getAssets().open(APK_ASSET)) {
                        byte[] buffer = new byte[16384];
                        while (bytesWritten < framedBytes()) {
                            int read = asset.read(buffer, 0, (int) Math.min(buffer.length, framedBytes() - bytesWritten));
                            require(read > 0, "FIXTURE_APK_ASSET_TRUNCATED");
                            if (test == Case.INTEGRITY_MISMATCH && bytesWritten == 0) buffer[0] ^= 1;
                            output.write(buffer, 0, read);
                            bytesWritten += read;
                        }
                        if (test != Case.TRUNCATION) require(asset.read() == -1, "FIXTURE_APK_ASSET_EXCESS");
                    }
                }
                output.flush();
            } catch (Exception rejected) {
                if (shutdown.getCount() != 0) failure.set(DownloadManagerProof.safeFailure(rejected));
            }
        }

        @Override public void close() throws Exception {
            shutdown.countDown();
            server.close();
            worker.join(8_000);
            require(!worker.isAlive(), "FIXTURE_THREAD_CLEANUP_FAILED");
        }
    }
}
