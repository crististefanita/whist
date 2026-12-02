# Public Web sanity

## Overview

The public compiled game runs two one-card hands, manual then AutoGame, in muted Edge with mobile emulation and zoom. It does not qualify native Chrome painting.

## Audit

- [Extent: 16 steps, 142 assertions, four inline captures](table-sanity/extent.html) · [Delivery receipt](table-sanity/delivery.json) · [Original observations](table-sanity/execution.json)

- [Supplemental offline delivery: one hand, six steps, seventeen assertions](offline/extent.html) · [Public asset hashes](offline/public-assets.json) · [Original browser observations](offline/execution.json) · [Anonymous Android APK download](offline/android-download.json)
- [iPhone Safari: 23 original XCTest comparisons and three inline captures](safari/extent.html) · [Original checks and separate visual review](safari/execution.json) · [Reproducible publication](safari/publication.json)

## Coordinate boundary

Measured rectangles use the observed visual-viewport origin. Raw offsets remain in the observations, so page panning cannot impersonate moving player frames.
