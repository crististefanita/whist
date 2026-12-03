# Isolated presentation units

## Overview

Run `:card-table-core:unitTest` to check isolated portable presentation decisions without starting Android or a browser.

## Verification boundary

- Units cover snapshot normalization, immutable ownership and exact width thresholds for headers and seat labels. JUnit retains their verdicts.
- Components compare measured layout profiles and verify game adapter behavior in Extent.
- Platform acceptance observes the rendered interface.

Follow the [shared testing strategy](../../../../docs/testing/README.md) for selection and reporting.
