# Whist Lab test strategy

## Overview

Start with the risk to a Whist contract. The [Testing strategy](ATF_TestingStrategy.md) owns test selection and acceptance. Use this index for executable checks and evidence.

## Choice of verification

### Contracts and test levels

| Question | Guide |
|---|---|
| Which module owns the test, and which level is declared? | [Testing guide and detailed matrix](ATF_TestingGuide.md) |
| Which boundary belongs at unit, component, integration or E2E level? | [Test architecture](execution/ATF_Architecture.md) |
| What selection do I run for my change? | [Collections and commands](execution/ATF_Collections.md) |
| How do I justify an AI decision without opponents’ actual hands? | [Components and oracles](components/ATF_AiComponents.md) |
| How do I transfer lessons to another game or a new product? | [Lessons, mocks and adapters](../learning/ATF_PolicyEvolution.md#lessons-to-other-games-and-products) |
| How do I check the rules and score of a game? | [Game verification](components/ATF_Gameplay.md) |

### Execution and qualification

| Question | Guide |
|---|---|
| How do I prepare and control the device? | [Android testing](ATF_Android.md) |
| In what order are release checks and evidence prepared? | [Qualification workflow](ATF_ReleaseQualification.md) |
| How do I stage, compile, resume and reuse a collection? | [Collection execution](execution/ATF_CollectionExecution.md) |
| Which evidence remains valid for a changed release? | [Evidence selection and admission](execution/ATF_ReleaseEvidence.md) |
| Who owns qualification checkpoints and recovery? | [Qualification execution](execution/ATF_QualificationExecution.md) |

### Presentation and evidence

| Question | Guide |
|---|---|
| How do I check geometry, scrolling and captures? | [Screen profiles](reporting/ATF_Display.md) |
| Where do shared presentation and adapter tests belong? | [Core and detailed module × level matrix](ATF_TestingGuide.md#gradle-and-browser-boundaries) |
| What can I check about the display without the emulator? | [Display components](components/ATF_DisplayComponents.md) |
| How do I check the game, geometry and gestures in the browser? | [Adapter and Playwright Components](../platform/ATF_BrowserPresentation.md#verification) |
| How do APK and Web reuse every-seat phase assertions? | [Shared table continuity](components/ATF_TableContinuity.md) |
| How do I verify score history across Android and Web? | [Shared score history and archived evidence](../game/ATF_ScoreHistory.md) |
| Where do pure report checks and component evidence belong? | [Reporting qualification](execution/ATF_CollectionExecution.md#reporting-qualification) |
| How do I audit Gradle components without parallel reports? | [Gradle capture and collections](components/ATF_GradleComponents.md) |

## From property to result

[From property to result](ATF_TestingStrategy.md#from-property-to-result)

## Common strategy

[Common strategy](ATF_TestingStrategy.md#common-strategy)

### Transfer of checks

[Transfer of checks](ATF_TestingStrategy.md#transfer-of-checks)

## What does it mean checked

[What does it mean checked](ATF_TestingStrategy.md#what-does-it-mean-checked)

## Results on versions

[Results on versions](ATF_TestingStrategy.md#results-on-versions)

## Shared presentation and test ownership

[Shared presentation and test ownership](ATF_TestingStrategy.md#shared-presentation-and-test-ownership)
