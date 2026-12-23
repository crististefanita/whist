# Hard proposal diagnostics with trump and stock

## Overview

This qualification compares the Hard proposal with an independent finite reference on earlier Romanian Whist positions with public trump and unused stock.

## Evidence

- The 12 positions cover three and four seats, five- to seven-card hands, and two to four completed tricks. The finite oracle and the production support agree on 46,095 labeled legal deals across the fixtures.
- The exact proposal distribution differs from uniform in eight positions, with a maximum total variation distance of 0.1543. The run records 196,608 production draws and separates finite coverage from legal support.
- For ownership and stock, the root mean square error drops from 8.44 and 8.63 to 3.84 and 3.89 percentage points as the budget grows from 32 to 512 draws. Three-seat estimates use neutral weights. At four seats, the probe uses weights from public bids.

The exact proposal shifts the ownership and stock marginals by up to 8.85 percentage points from the uniform finite reference.

- [Qualification receipt](evidence/qualification.json)
- [Decision model and sample limits](../../../docs/ai/ATF_DecisionModel.md#reproducibility-and-limits)
