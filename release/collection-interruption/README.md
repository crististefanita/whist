# Android trick collection after table detachment

## Overview

Detaching the current Whist table suspends the completed-trick interval and drops its pending callbacks. The replacement table resumes the interval on its first draw.

## Evidence

The controlled five-seat cases detach before the first draw and after 400 ms of the 1,500 ms visible interval. A duplicate detach and a simultaneous configuration refresh queue one replacement. Late callbacks from the old table leave the session and the replacement intact.

- The full offline Gradle Display suite reconciled 112 passing JUnit cases with one audit HTML. A control that kept listener cleanup and removed only the refresh notification failed at the detach assertion.
- On the Android API 28 portrait emulator, an instrumented removal of the actual table before pre-draw preserved the 1,500 ms interval with system animations enabled and disabled. Only the replacement started the collection, and the score screen released the collection listeners.
- System overlays and a blank capture limit the retained PNGs to diagnostics. Native pixel and frame-pacing acceptance stays in [Android feedback](../../docs/feedback/platform/ATF_Android.md#qualification-of-visual-changes).

- [Qualification receipt](evidence/qualification.json)
- [Display component contract](../../docs/testing/components/ATF_DisplayComponents.md)
