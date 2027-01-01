# Isolated presentation units

## Overview

Run `:card-table-core:unitTest` to check isolated portable presentation decisions without starting Android or a browser.

## Verification boundary

- Units cover snapshot normalization, immutable ownership and exact width thresholds for headers and seat labels. JUnit retains their verdicts.
- The [dense hand matrix](java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java) covers 9–17 cards across seven logical widths and seven pixel densities. It checks eight-card spacing, portrait height, viewport fit, readable indices and access to both full end cards. [Hand geometry](java/ro/cardtable/ui/hand/HandGeometryTest.java) owns rounding and lift clearance.
- [Table region geometry](java/ro/cardtable/ui/table/TableGeometryTest.java) checks 2,376 distinct arrangements, the bounds of each region, overlaps and the human seat anchor. Display retains the composed bidding and phase checks. It also checks the six-seat arc beside a wide bid panel and rejects layouts with insufficient board space. The safe bid band and the pixel-rounded opponent arc are covered in 42 four-seat layouts. The containment matrix checks 300 existing table layouts at normal text size. Display covers the mounted table across phases.
- [Trump text fit](java/ro/cardtable/ui/table/TrumpTileTextFitTest.java) checks the two-line frame, text fitting and measurement validation. Display keeps the rendered card and game adapter checks.
- [Seat measurements](java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java) check multiline action placement, fresh measurements, frame reservation and equalized seat slots. Display keeps the localized seat labels and rendered phase changes.
- [Played-card metrics](java/ro/cardtable/ui/table/PlayedCardMetricsTest.java) check portrait proportions, shorter viewports, rejected dimensions and the standard played-card slots at three to six seats. Display keeps the composed trick and seat placement checks.
- Components compare measured layout profiles and verify game adapter behavior in Extent.
- Platform acceptance observes the rendered interface.

Follow the [shared testing strategy](../../../../docs/testing/README.md) for selection and reporting.
