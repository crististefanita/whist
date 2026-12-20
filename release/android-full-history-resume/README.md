# Complete Android history and active-match resumption

## Overview

The installed, signed Whist APK was checked on Android API 28 in portrait at the system’s default text size. The probe resumed a legal four-seat Romanian Whist fixture through the app menu in English.

## Evidence

- The native history dialog exposed 92 settled cells and four pending cells with three cards played in hand 24. The saved checkpoint was byte-identical before leaving the activity, after it stopped and in a new app process.
- The last card was played through the app control. The final dialog exposed all 96 cells across 24 hands, including 28 fulfilled and 68 missed contracts. The probe scrolled the native dialog for every opening.
- The retained evidence includes six PNGs, accessibility trees and the active and final checkpoints. The receipt binds their sizes and hashes to the signed APK and both source editions.

- [Qualification receipt](evidence/qualification.json)
- [Score history contract](../../docs/game/ATF_ScoreHistory.md)
