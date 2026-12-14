<a id="governance-kit"></a>
# Governance Kit — shared rules, local policies

## Overview

Governance Kit provides one implementation of portable documentation and source checks. The consuming project retains its inventory, explicit profile and JUnit tests that decide acceptance.

| Responsibility | Owner | Boundary |
|---|---|---|
| Algorithms, diagnostics and negative regressions | Library | No application rules |
| Modules, exceptions and additional requirements | Consumer | No copied algorithms |
| JUnit selection and execution evidence | Local wrapper | No implicit test discovery from a JAR |

## Integration

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g20`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

## Verifiable contract

Whist passes the original diagram and legend to Governance Kit. A plain title or one enclosed in `<strong>` is accepted. [Local adoption evidence](../artifacts/governance-legend-adoption/README.md)

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

- Local tests invoke shared rules and retain their negative fixtures.
- Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.

## Current source-analysis boundary

| Owner | Source-analysis responsibility |
|---|---|
| Core | Unicode, comments and literals |
| Governance Kit | Admitted source batches, syntax facts, reusable rules and diagnostics |
| Whist | Thresholds, annotation identities and evidence protocol |

[The integration guide](../docs/governance/ATF_Governance_Library.md#source-analysis-and-native-policy) records these boundaries and the controlled native acceptance.
