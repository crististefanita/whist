package ro.atf.whist.downloadproof;

import android.app.Activity;
import android.app.DownloadManager;
import android.app.Instrumentation;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Base64;

import java.io.File;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.zip.CRC32;
import java.util.zip.ZipFile;

import org.json.JSONArray;
import org.json.JSONObject;

/** Opt-in test process. Only DownloadManager supplies bytes to the archive verifier. */
public final class DownloadManagerProof extends Instrumentation {
    private static final String RELEASE_ROOT = "https://github.com/crististefanita/whist/releases/download/v";
    private static final long DEADLINE_MS = 240000;
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private Bundle input;

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        input = arguments;
        start();
    }

    @Override public void onStart() {
        var result = new Bundle();
        var proof = new JSONObject();
        var cleanup = new JSONArray();
        var downloads = new ArrayList<Long>();
        var files = new ArrayList<File>();
        Context context = getTargetContext();
        DownloadManager manager = context.getSystemService(DownloadManager.class);
        String failure = null;
        try {
            proof.put("schemaVersion", 1).put("api", Build.VERSION.SDK_INT).put("adapter", context.getPackageName());
            require(Build.VERSION.SDK_INT == 28, "EXPECTED_API_28");
            require(manager != null, "DOWNLOAD_MANAGER_UNAVAILABLE");
            String encoded = input.getString("identity");
            require(encoded != null && encoded.length() < 8192, "EXPECTED_RELEASE_IDENTITY");
            var expected = new JSONObject(new String(Base64.decode(encoded, Base64.NO_WRAP), StandardCharsets.UTF_8));
            String version = expected.getString("versionName");
            require(version.matches("[0-9]+\\.[0-9]+\\.[0-9]+"), "EXPECTED_RELEASE_VERSION");
            String fileName = "WhistLab-" + version + ".apk";
            String releaseUrl = RELEASE_ROOT + version + "/" + fileName;
            require(releaseUrl.equals(expected.getString("apkUrl")) && (releaseUrl + ".sha256").equals(expected.getString("checksumUrl")),
                    "EXPECTED_CANONICAL_RELEASE_URLS");
            require("ro.whistlab.app".equals(expected.getString("applicationId")), "EXPECTED_WHIST_PACKAGE");
            String expectedSha = digestPin(expected, "apkSha256");
            String checksumSha = digestPin(expected, "checksumSha256");
            String expectedSigner = digestPin(expected, "certificateSha256");
            long apkSize = expected.getLong("apkBytes");
            long checksumSize = expected.getLong("checksumBytes");
            require(apkSize > 0 && apkSize <= 100_000_000 && checksumSize > 0 && checksumSize <= 512, "EXPECTED_RELEASE_SIZES");

            var checksumReceipt = new JSONObject();
            proof.put("checksumTransfer", checksumReceipt);
            File checksum = receive(context, manager, releaseUrl + ".sha256", checksumSize, checksumSha, ".sha256", downloads, files, checksumReceipt, DEADLINE_MS);
            byte[] line = new byte[(int) checksumSize];
            try (var file = new DataInputStream(new FileInputStream(checksum))) {
                file.readFully(line);
                require(file.read() == -1, "CHECKSUM_READ");
            }
            String[] fields = new String(line, StandardCharsets.UTF_8).trim().split("\\s+");
            require(fields.length == 2 && expectedSha.equals(fields[0]) && fileName.equals(fields[1]), "CHECKSUM_BINDS_APK");
            checksumReceipt.put("sidecarNamesExpectedApk", true);

            var apkReceipt = new JSONObject();
            proof.put("apkTransfer", apkReceipt);
            File apk = receive(context, manager, releaseUrl, apkSize, expectedSha, ".apk", downloads, files, apkReceipt, DEADLINE_MS);
            proof.put("zip", verifyArchive(apk));
            var packageReceipt = new JSONObject();
            proof.put("packageManager", packageReceipt);
            verifyPackage(context.getPackageManager(), apk, expected, expectedSigner, packageReceipt);
        } catch (Exception exception) {
            failure = safeFailure(exception);
        } finally {
            try {
                String cleanupFailure = cleanupDownloads(manager, downloads, files, cleanup);
                if (failure == null) failure = cleanupFailure;
                proof.put("cleanup", cleanup).put("status", failure == null ? "PASS" : "FAIL");
                if (failure != null) proof.put("failure", failure);
                result.putString("atfDownloadProof64", Base64.encodeToString(proof.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
            } catch (Exception exception) {
                result.putString("atfDownloadReportError", safeFailure(exception));
                failure = "REPORT_WRITE_FAILED";
            }
            finish(failure == null ? Activity.RESULT_OK : Activity.RESULT_CANCELED, result);
        }
    }

    static String cleanupDownloads(DownloadManager manager, List<Long> downloads, List<File> files,
                                   JSONArray cleanup) throws Exception {
        String failure = null;
        for (long download : downloads) {
            try {
                int removed = manager.remove(download);
                boolean stillVisible = snapshot(manager, download) != null;
                cleanup.put(new JSONObject().put("kind", "ownedDownload").put("id", download)
                        .put("removedRows", removed).put("stillVisible", stillVisible));
                if ((removed != 1 || stillVisible) && failure == null) failure = "DOWNLOAD_CLEANUP_FAILED";
            } catch (Exception exception) {
                cleanup.put(new JSONObject().put("kind", "ownedDownload").put("id", download)
                        .put("error", safeFailure(exception)));
                if (failure == null) failure = "DOWNLOAD_CLEANUP_FAILED";
            }
        }
        for (File file : files) {
            boolean existed = file.exists();
            if (existed) file.delete();
            boolean absent = !file.exists();
            cleanup.put(new JSONObject().put("kind", "ownedPrivateArchiveCopy")
                    .put("existedBeforeCleanup", existed).put("absent", absent));
            if (!absent && failure == null) failure = "DESTINATION_CLEANUP_FAILED";
        }
        return failure;
    }

    static File receive(Context context, DownloadManager manager, String url, long size, String expectedSha, String suffix,
                                List<Long> downloads, List<File> files, JSONObject receipt, long deadlineMs) throws Exception {
        return receive(context, manager, url, size, expectedSha, suffix, downloads, files, receipt, deadlineMs, 0, null);
    }

    static File receive(Context context, DownloadManager manager, String url, long size, String expectedSha, String suffix,
                                List<Long> downloads, List<File> files, JSONObject receipt, long deadlineMs,
                                long requestAdmissionMs, LongSupplier fixtureRequestAt) throws Exception {
        long start = SystemClock.elapsedRealtime();
        File area = context.getCacheDir();
        require(area != null && area.isDirectory(), "APP_PRIVATE_DOWNLOAD_CACHE_UNAVAILABLE");
        String name = "whist-proof-" + UUID.randomUUID() + suffix;
        File destination = new File(area, name);
        require(!destination.exists(), "DOWNLOAD_DESTINATION_ALREADY_EXISTS");
        files.add(destination);
        var request = new DownloadManager.Request(Uri.parse(url)).setTitle("Whist distribution proof")
                .setVisibleInDownloadsUi(false);
        long id = manager.enqueue(request);
        downloads.add(id);
        var observations = new JSONArray();
        receipt.put("id", id).put("expectedBytes", size).put("expectedSha256", expectedSha).put("statusTransitions", observations)
                .put("destinationInitiallyAbsent", true)
                .put("input", "DownloadManager provider-managed destination via openDownloadedFile")
                .put("staging", "app-private cache")
                .put("watchdogMs", deadlineMs);
        if (fixtureRequestAt != null) receipt.put("requestAdmissionWatchdogMs", requestAdmissionMs);
        int previousStatus = -1;
        int previousReason = -1;
        while (true) {
            long elapsed = SystemClock.elapsedRealtime() - start;
            JSONObject state = snapshot(manager, id);
            require(state != null, "DOWNLOAD_ENTRY_NOT_VISIBLE");
            int status = state.getInt("status");
            int reason = state.getInt("reason");
            if (previousStatus != status || previousReason != reason) {
                observations.put(state.put("elapsedMs", elapsed));
                previousStatus = status;
                previousReason = reason;
            }
            receipt.put("downloadManager", state).put("durationMs", elapsed);
            long responseElapsed = elapsed;
            if (fixtureRequestAt != null) {
                long requestAt = fixtureRequestAt.getAsLong();
                if (requestAt >= 0) receipt.put("fixtureRequestAdmissionMs", requestAt - start);
                responseElapsed = fixtureResponseElapsed(start, SystemClock.elapsedRealtime(), requestAt, requestAdmissionMs,
                        status == DownloadManager.STATUS_SUCCESSFUL || status == DownloadManager.STATUS_FAILED);
                if (responseElapsed >= 0) receipt.put("fixtureResponseDurationMs", responseElapsed);
            }
            if (status == DownloadManager.STATUS_SUCCESSFUL) break;
            require(status != DownloadManager.STATUS_FAILED, "DOWNLOAD_MANAGER_FAILED_" + reason);
            require(responseElapsed < deadlineMs, "DOWNLOAD_MANAGER_DEADLINE");
            SystemClock.sleep(250);
        }
        ParcelFileDescriptor descriptor = manager.openDownloadedFile(id);
        require(descriptor != null, "DOWNLOAD_MANAGER_DESCRIPTOR_UNAVAILABLE");
        long count = 0;
        long descriptorSize;
        try (var input = new ParcelFileDescriptor.AutoCloseInputStream(descriptor);
                var output = new FileOutputStream(destination)) {
            descriptorSize = descriptor.getStatSize();
            receipt.put("descriptorDeclaredBytes", descriptorSize);
            byte[] buffer = new byte[16384];
            int length;
            while ((length = input.read(buffer)) != -1) {
                count += length;
                if (count > size) receipt.put("receivedBytes", count);
                require(count <= size, "APK_RESPONSE_TOO_LARGE");
                output.write(buffer, 0, length);
            }
        }
        JSONObject terminal = receipt.getJSONObject("downloadManager");
        long declaredSize = terminal.getLong("totalBytes");
        long stagedBytes = destination.length();
        receipt.put("destinationBytes", stagedBytes).put("receivedBytes", count);
        require(destination.isFile() && stagedBytes == size && count == size
                && terminal.getLong("bytesDownloaded") == size && (declaredSize < 0 || declaredSize == size)
                && (descriptorSize < 0 || descriptorSize == size), "APK_RESPONSE_LENGTH");

        var digest = MessageDigest.getInstance("SHA-256");
        long inspectedBytes = 0;
        try (var input = new FileInputStream(destination)) {
            byte[] buffer = new byte[16384];
            int length;
            while ((length = input.read(buffer)) != -1) {
                inspectedBytes += length;
                require(inspectedBytes <= size, "APK_RESPONSE_TOO_LARGE");
                digest.update(buffer, 0, length);
            }
        }
        String actualSha = hex(digest.digest());
        receipt.put("verifiedFileBytes", inspectedBytes).put("receivedSha256", actualSha);
        require(inspectedBytes == size, "APK_RESPONSE_LENGTH");
        require(actualSha.equals(expectedSha), "APK_RESPONSE_SHA256");
        return destination;
    }

    static long fixtureResponseElapsed(long start, long now, long requestAt, long admissionMs, boolean terminal)
            throws IOException {
        if (requestAt < 0) {
            require(!terminal, "DOWNLOAD_MANAGER_TERMINAL_BEFORE_FIXTURE_REQUEST");
            require(now - start < admissionMs, "DOWNLOAD_MANAGER_REQUEST_ADMISSION_DEADLINE");
            return -1;
        }
        require(requestAt - start < admissionMs, "DOWNLOAD_MANAGER_REQUEST_ADMISSION_DEADLINE");
        return Math.max(0, now - requestAt);
    }

    private static JSONObject snapshot(DownloadManager manager, long id) throws Exception {
        try (Cursor cursor = manager.query(new DownloadManager.Query().setFilterById(id))) {
            if (cursor == null || !cursor.moveToFirst()) return null;
            return new JSONObject().put("status", column(cursor, DownloadManager.COLUMN_STATUS))
                    .put("reason", column(cursor, DownloadManager.COLUMN_REASON))
                    .put("bytesDownloaded", column(cursor, DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    .put("totalBytes", column(cursor, DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
        }
    }

    private static long column(Cursor cursor, String name) { return cursor.getLong(cursor.getColumnIndexOrThrow(name)); }

    static JSONObject verifyArchive(File apk) throws Exception {
        var names = new HashSet<String>();
        int checked = 0;
        try (var zip = new ZipFile(apk)) {
            var entries = zip.entries();
            byte[] buffer = new byte[16384];
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                require(names.add(entry.getName()), "APK_DUPLICATE_ZIP_ENTRY");
                if (entry.isDirectory()) continue;
                var crc = new CRC32();
                long size = 0;
                try (var content = zip.getInputStream(entry)) {
                    int count;
                    while ((count = content.read(buffer)) != -1) {
                        size += count;
                        crc.update(buffer, 0, count);
                    }
                }
                require(size == entry.getSize() && crc.getValue() == entry.getCrc(), "APK_ZIP_CRC");
                checked++;
            }
        }
        require(names.contains("AndroidManifest.xml") && names.contains("classes.dex"), "APK_REQUIRED_ZIP_ENTRIES");
        return new JSONObject().put("crc", "PASS").put("checkedEntries", checked);
    }

    @SuppressWarnings("deprecation")
    static void verifyPackage(PackageManager packages, File apk, JSONObject expected, String pin,
                              JSONObject observedSigners) throws Exception {
        // Android 9 collects archive certificates only when GET_SIGNATURES is set.
        PackageInfo modern = packages.getPackageArchiveInfo(apk.getAbsolutePath(),
                PackageManager.GET_SIGNING_CERTIFICATES | PackageManager.GET_SIGNATURES);
        PackageInfo legacy = packages.getPackageArchiveInfo(apk.getAbsolutePath(), PackageManager.GET_SIGNATURES);
        require(modern != null && legacy != null && modern.signingInfo != null, "PACKAGE_MANAGER_ARCHIVE_UNAVAILABLE");
        for (PackageInfo observed : new PackageInfo[]{modern, legacy}) {
            require(expected.getString("applicationId").equals(observed.packageName)
                    && expected.getString("versionName").equals(observed.versionName)
                    && expected.getLong("versionCode") == observed.getLongVersionCode(), "PACKAGE_MANAGER_IDENTITY");
        }
        Signature[] legacySigners = legacy.signatures;
        require(!modern.signingInfo.hasMultipleSigners(), "PACKAGE_MANAGER_MULTIPLE_SIGNERS");
        String current = onlyCertificate(modern.signingInfo.getApkContentsSigners());
        String history = onlyCertificate(modern.signingInfo.getSigningCertificateHistory());
        String oldApi = onlyCertificate(legacySigners);
        observedSigners.put("applicationId", modern.packageName).put("versionName", modern.versionName)
                .put("versionCode", modern.getLongVersionCode()).put("GET_SIGNING_CERTIFICATES", current)
                .put("signingCertificateHistory", history).put("GET_SIGNATURES", oldApi);
        require(pin.equals(current) && pin.equals(history) && pin.equals(oldApi), "PACKAGE_MANAGER_CERTIFICATE_MISMATCH");
    }

    private static String onlyCertificate(Signature[] signatures) throws Exception {
        require(signatures != null && signatures.length == 1, "PACKAGE_MANAGER_EXPECTED_SIGNER");
        return hex(MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray()));
    }

    private static String digestPin(JSONObject expected, String key) throws Exception {
        String value = expected.getString(key);
        require(value.matches("[a-f0-9]{64}"), "EXPECTED_DIGEST_" + key);
        return value;
    }

    private static String hex(byte[] bytes) {
        var text = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) text.append(HEX[(value & 255) >>> 4]).append(HEX[value & 15]);
        return text.toString();
    }

    static String safeFailure(Exception exception) {
        String message = exception.getMessage();
        return message != null && message.matches("[a-zA-Z0-9_]+") ? message : exception.getClass().getSimpleName();
    }

    private static void require(boolean valid, String reason) throws IOException {
        if (!valid) throw new IOException(reason);
    }
}
