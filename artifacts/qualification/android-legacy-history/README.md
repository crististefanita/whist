# Importing a legacy score history on Android

## Overview

The signed Whist APK resumes a match from the legacy history format. The qualification verifies the migrated checkpoint and the installed score history.

## Evidence

- The signed APK resumed the original version 2 checkpoint on Android API 28. Both openings showed the unrecorded first hand and its retained opening totals. The four seats kept the expected bids, tricks, points and totals on the recovered hand.
- The actual dialog’s accessibility values agreed with the production view. The app-view Canvas showed the bid strike only on the missed contract. A complete checkpoint supplied a control for recorded outcomes and markers.
- The offline Gradle History suite passed 71 tests. The audit reconciled all 71 JUnit results with one canonical HTML report.

- [Qualification receipt](evidence/qualification.json)
- [Score history contract](../../../docs/game/ATF_ScoreHistory.md)
