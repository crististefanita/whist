# Java test coverage

## Overview

JaCoCo records which bytecode an explicit set of tests executes. Use its counters to locate decisions worth reviewing, then inspect the assertions that establish the expected behavior.

| Counter | Review question |
|---|---|
| Instruction | Which operations did this test selection execute? |
| Line | Which source lines need a closer look? |
| Branch | Which `if` or `switch` outcomes did the selection reach? An absent denominator is N/A. |

Exception handling is outside the [JaCoCo branch counter](https://www.jacoco.org/jacoco/trunk/doc/counters.html). Review exception type, cause and recovery assertions alongside the counters.

## Run a selected cohort

The Maven [coverage profile](../../pom.xml) follows the repository model of attaching one agent to one reused Surefire fork per module. The Gradle engine retains its own [coverage task](../../whist-lab-app/game-core/build.gradle).

<details>
<summary><strong>Measure coverage for the selected tests</strong></summary>

```powershell
mvn -Pcoverage-audit -pl atf-tests -am "-Dtest=$testSelector" '-Dsurefire.failIfNoSpecifiedTests=false' verify
```

</details>

- Run from a fresh external source snapshot. Keep the exact selector, source identity and JUnit results with each cohort.
- Retain `target/coverage/jacoco.exec` and `target/coverage/report` per executed Maven module. XML and CSV support comparison, and the HTML is the reader view.
- Compare the same production class bytes, class and method names and counters. Preserve the baseline before starting another cohort.
- Mark missing data, class mismatches and unexpected test selection as incomplete. Child JVMs need their own measurement when their behavior matters to the comparison.

## Decide the test layer

| Evidence to preserve | Appropriate layer |
|---|---|
| Pure decision or parser behavior with controlled inputs and a direct assertion | Unit tests carry the case matrix. |
| Wiring, serialization boundaries, process outcomes or adapters collaborating | Components retain a small contract with Extent evidence. |
| Real browser, Android or native platform behavior | Platform scenarios retain the checks that need the runtime. |

- Compare the unit candidate against the same source with the original component cases, then check every retained positive and negative expectation.
- Keep cases that establish the boundary, including original error causes and observable side effects. Coverage parity alone cannot demonstrate functional parity.
- Verify missing-class diagnostics and acceptance of the repaired native report at unit level. Keep producer exit, invocation metadata and report freshness in the audited CLI component.
- Keep [static-analysis observations](source/ATF_StaticAnalysis.md), coverage measurements and Extent comparisons in their respective evidence formats.
- Record actionable gaps in [governance feedback](../feedback/ATF_Governance.md#native-static-analysis).

[Governance index](README.md) · [Testing strategy](../testing/ATF_TestingGuide.md)
