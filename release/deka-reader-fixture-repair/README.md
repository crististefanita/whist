# DEKA · Reader selection fixture

## Overview

- The Whist fixture follows the Chess route from source owner to executable selection and retained evidence.
- The baseline expected three groups after a change to an unsealed reader. All seven ran under conservative admission.
- The reviewed-seal control uses an admitted reader to verify precise selection and reuse.

## Controls

| Control | Expected selection |
| --- | --- |
| Code-only change to the Android reader | Three groups run and four reuse their original reports. |
| Code and matching reviewed seal change for the documentation governance reader | The same three groups run. The other four retain their original Extent report and receipt bytes, including JUnit identities. |
| A seal change with no matching reader | All seven groups run. |

<a id="concurrent-reader-selection"></a>

## Concurrent Maven proof

```mermaid
flowchart LR
    accTitle: Verify reviewed reader selection while EN and RO run concurrently
    accDescr: The shared Maven cache supplies both ownership suites, which record independent JUnit and Extent evidence.
    CACHE["Shared Maven cache"] -->|supplies| EN["EN ownership suite"]
    CACHE -->|supplies| RO["RO ownership suite"]
    EN -->|records| EVIDENCE["JUnit and Extent"]
    RO -->|records| EVIDENCE
```

<details>
<summary><strong>Legend — concurrent proof</strong></summary>

- The offline Maven suites use the read-only shared cache and run with overlapping execution windows.
- The reviewed-reader selection in RO has the standard two-minute command deadline. The selector and assertions are preserved.
- The receipt binds the full suite results to their source revisions and records the observed overlap.

</details>

- [Concurrent Maven qualification](evidence/maven-reviewed-reader-selection.json)

- [Qualification receipt](evidence/qualification.json)
- [Maven documentation reuse qualification](evidence/maven-documentation-reuse.json)
- [Whist executable knowledge](../../docs/governance/ATF_ExecutableKnowledge.md)
- [Chess executable test matrix](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)
