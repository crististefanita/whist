# Hold’em Web qualification of the pinned 0.5 pair

## Overview

The Hold’em Web adapter used the immutable runtime and shared test JARs pinned at 0.5. The producer manifest and checksums identify the package exercised by the normal Hold’em launcher.

```mermaid
flowchart LR
    P["Whist producer manifest"] -->|binds hashes of| J["Runtime and shared tests 0.5"]
    J -->|supplies pinned inputs to| H["Holdem component launcher"]
    H -->|runs| T["Shared component cases"]
    H -->|builds| A["Holdem Web adapter"]
    A -->|runs| G["Local game session"]
```

<details>
<summary><strong>Legend — producer bytes and consumer behavior</strong></summary>

- The restored manifest matches the original producer and the consumer copy. All 73 source rows reconcile, including the exact HistoryContent bytes from the published Android core source JAR.
- A fresh Windows checkout retains the checksum sidecars. The verifier refused a drifted manifest, converted checksum and wrong pin.
- Rentz retains its independently qualified 0.6 pair.

</details>

| Check | Result |
| --- | --- |
| Shared contract | 51 of 51 cases passed through the normal Hold’em component launcher. |
| Actual adapter | Two four-seat Normal hands settled through the loopback HTTP API. The run checked legal action order, one revision per accepted action, chip conservation and stable reopening. |
| Android identity | The 13 pinned package files and associated manifests matched before and after the Web run. The APK identity comes from its published metadata. The anonymous URL returned HTTP 404. |

The standard Edge run found a separate module-delivery gap in the 0.5 pin. [Current delivery and 0.7 qualification](../web-browser-07-shared-package/README.md#holdem-five-six-seat-web)

- [Hold’em Web qualification receipt](evidence/qualification.json)
- [Published compatibility pair and consumer pins](../../../atf-ui-browser/README.md#adapter-library)
- [Browser 0.7 shared package qualification](../web-browser-07-shared-package/README.md)
