# Internal references for repeated report bodies

## Overview

This feasibility probe uses an original Extent component report from Whist 0.34.0. It stores repeated byte-identical bodies once and links each original occurrence to its content inside a detached HTML file. The file decreased from 32,908,144 to 17,362,599 bytes.

## Evidence

The probe compares each reconstructed body with its original and verifies complete text in an offline browser under the original report owner. The receipt records report hashes, net file size and the rejection of invalid references.

- [Feasibility receipt](evidence/qualification.json)
- [Report handoff contract](../../../docs/testing/reporting/ATF_Handoff.md)
