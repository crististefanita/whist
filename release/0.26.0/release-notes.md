# Whist Lab 0.26.0
Score-aware independent play, durable AI learning batches and improved table-state observation.

## Changes

- Keep independent-player decisions aligned with score position while preserving the Normal and Hard policy contracts.
- Publish complete offline learning batches atomically and preserve recovery when a process stops during publication.
- Preserve achievement navigation and capture rendered table state for stable component verification.
- Reuse component and signed APK flow evidence only when source, suite inputs and APK bytes pass the sealed reuse checks.

## Audit

The qualified component and Android flow evidence is indexed at [the commit-pinned Extent dossier](https://github.com/crististefanita/whist/blob/186a00f16909d36fc01e35959da8d3bf2e4dabd5/release/0.26.0/reports/README.md).