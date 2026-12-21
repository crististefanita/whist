# DEKA · Reader selection fixture

## Overview

The Whist ownership fixture follows the same handoff used in the Chess test matrix, from the source owner to the exact executable scope and its retained evidence.

The original compound fixture attributed a changed seal to a reader that had no admitted seal and expected three groups. The baseline selected all seven. The corrected fixture uses an admitted reader for the reviewed-seal case.

## Controls

| Control | Expected selection |
| --- | --- |
| Code-only change to the Android reader | Three groups run and four reuse their original reports. |
| Code and matching reviewed seal change for the documentation governance reader | The same three groups run. The other four retain their original Extent report and receipt bytes, including JUnit identities. |
| A seal change with no matching reader | All seven groups run. |

- [Qualification receipt](evidence/qualification.json)
- [Maven documentation reuse qualification](evidence/maven-documentation-reuse.json)
- [Whist executable knowledge](../../docs/governance/ATF_ExecutableKnowledge.md)
- [Chess executable test matrix](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)
