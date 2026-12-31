# Portable presentation component tests

## Overview

Components exercise the real portable implementation using explicit content, dimensions and controlled collaborators. Each component records its inputs and evaluated expected/actual assertions in Extent. Continuity and resolution matrices contain no pictures.

## Organization

Packages follow the production responsibilities for cards, hands, menus, score, seats, table and turn pacing. Boundary components reject cross-module coupling and invalid observations.

The [isolated units](../unitTest/README.md) own the width, density and hand-size calculations, with JUnit diagnostics.

## Adapter contracts

- Core fixtures accept immutable identified regions in logical coordinates; one oracle compares identities, order and bounds.
- Android measurements remove density and insets; browser measurements remove scene origin and scale.
- Game-specific schedules and legal cases remain in the game provider.

[Testing strategy](../../../../docs/testing/README.md) · [Detailed matrix](../../../../docs/testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix) · [Shared phase contract](../../../../docs/testing/components/ATF_TableContinuity.md)
