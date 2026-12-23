# Android storage and disposable-profile recovery

## Overview

The versioned storage instrumentation ran on Android API 28 in an owned disposable user. The signed APK has equivalent runtime inputs on both Whist editions.

## Evidence

- The runner completed all 19 checks in four ordered phases. Interrupted checkpoint and ranking writes recovered through Android storage across processes. The recovered checkpoint kept its identity and exact bytes.
- The checks distinguished empty preferences from invalid JSON, a wrong preference type and unreadable XML. Damaged checkpoint and ranking data were retained, and the XML error appeared in English and Romanian.
- The phase verifier reconciled the full case inventory. Cleanup removed the test user and packages and restored the original device state.

## Disposable profile

The first attempt installed the signed APK and unlocked its owned test user. After the host interrupted the run, recovery removed that user under the same lease and restored Owner with Whist packages absent. The recovery receipt records `NOT_RUN`.

A fresh user then ran all four storage phases successfully and was removed. The two attempts retain separate journals and verdicts.

- [Qualification receipt](evidence/qualification.json)
- [Storage recovery contract](../../../docs/testing/ATF_Android.md#storage-recovery)
