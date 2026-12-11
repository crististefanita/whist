# Whist Lab 0.29.2

Whist Lab 0.29.2 updates the signed Android test edition and qualification recovery.

## Download

- [APK](https://github.com/crististefanita/whist/releases/download/v0.29.2/WhistLab-0.29.2.apk)
- [SHA-256](https://github.com/crististefanita/whist/releases/download/v0.29.2/WhistLab-0.29.2.apk.sha256)

## Changes since 0.29.1

- Retry transient atomic checkpoint locks on Windows while keeping the original checkpoint on failure.
- Keep a LangGraph verdict without a stage receipt and resume only the commands that still need evidence.
- Publish the signed test APK with its diff selection, original component evidence and recovery receipts.

## Documentation

- [Qualification reports](https://github.com/crististefanita/whist/blob/3e3d39af362915c89d48083c37f693cadafb5fef/release/0.29.2/reports/README.md)
