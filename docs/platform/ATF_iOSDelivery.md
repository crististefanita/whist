# iOS delivery status

## Overview

The Whist APK is an Android package and cannot be installed on iPhone or iPad. The
iOS application packages the complete shared interface and TeaVM engine in
WKWebView, with native asset admission, local delivery and persistent storage.
Shared Java rules remain the source for AI, bidding, scoring and checkpoints;
J2ObjC is confined to reference tests.

## Browser installation on iPhone

The public Web edition is the user-facing installation path on iPhone and iPad: open Whist in Safari and add it to the home screen as a Web app. Its complete local engine and verified asset cache support play after the first online load. Saved profiles and checkpoints belong to that browser/app storage, not to an Apple or GitHub account. [Installation, offline admission and storage limits](../../atf-ui-browser/README.md#install-on-iphone-android-or-desktop)

This delivery path is separate from the native simulator application and its Apple distribution gates. An APK remains Android-only.

## Release status

- Native iOS distribution is parked; the executable release policy records
  `platforms.ios.status = PARKED` and `activeReleaseGate = false`.
- Current release plans qualify Android only. An Android APK is never evidence of
  iOS support.
- The retained native workflow and iOS gate definitions are not part of active
  release qualification.

## Reactivation criteria

Reactivation requires a reviewed policy change and qualified native delivery gates.
Before enabling the platform, verify the current Apple toolchain and runner
availability, retain a complete native test path, produce the declared Apple
artifact, and validate signing and distribution independently from Android. The
policy must then explicitly make iOS an active release target; documentation or a
successful Android release cannot do this implicitly.

The standalone [iOS workflow](../../.github/workflows/ios.yml) performs native
engineering checks: it admits a source-bound interface bundle, runs shared
conformance comparisons in the real WebKit Worker, checks the translated reference
engine independently and runs one short iPhone journey with screenshots. The game executes locally inside the app; the runner supplies
the Mac and Xcode used for qualification. Such a run does not qualify a release while
the policy marks iOS as parked.

[Apple platform releases](https://developer.apple.com/news/releases/) ·
[Xcode system requirements](https://developer.apple.com/xcode/system-requirements/) ·
[J2ObjC project and limits](https://github.com/google/j2objc)

## Delivery boundary

Before activating distribution, build and test the native app on a reviewed source commit,
retain the simulator result, then separately qualify signing, physical-device
installation and the chosen Apple distribution channel. Keep the resulting
`xcarchive` or IPA and its evidence distinct from the Android APK and release
receipts.

[Android delivery](ATF_AndroidDelivery.md) · [Local iOS adapter](../../ios/README.md)
