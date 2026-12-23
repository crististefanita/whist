# Browser 0.7 shared package qualification

## Overview

The Whist producer published one runtime and shared test JAR pair. The existing Rentz and Hold’em launchers qualified those same bytes with candidate pins in isolated checkouts.

```mermaid
flowchart LR
    SOURCE["Whist source"] -->|builds| PAIR["Browser 0.7<br/>JAR pair"]
    MANIFEST["Producer manifest"] -->|binds| PAIR
    PAIR -->|runs in| RENTZ["Rentz adapter"]
    PAIR -->|runs in| HOLDEM["Hold’em adapter"]
    RENTZ -->|records| PROOF["Acceptance evidence"]
    HOLDEM -->|records| PROOF
    APK["Signed Android releases"] -->|supplies identity to| PROOF
```

<details>
<summary><strong>Legend — producer bytes and consumer checks</strong></summary>

- The manifest binds both JARs and all 108 producer inputs to the reviewed Whist commit. Both consumers read the same package directory through their normal verifier.
- The extracted flow tests use the plan carried in the test JAR. The omitted-plan control failed at load time.
- The signed Android releases are independent producer-owned artifacts. The before and after checks bind the same bytes and signer to each release.

</details>

## Verification

| Check | Result |
| --- | --- |
| Export | 17 tests passed from the extracted archive and 6 from the source plan. The consumer verifiers refused a foreign producer commit. |
| Rentz | 51 shared cases and 10,187 adapter checks passed. A normal Levate hand settled, showed the same four totals in score and history, and reopened at the saved state. |
| Hold’em | 51 shared cases passed and the adapter compiled. A normal hand reached a five-card showdown with 8,000 chips conserved and reopened at the saved state. |
| Android identity | Whist 0.34.0, Rentz 0.36.6 and Hold’em 0.20.0 kept their published SHA-256, package identity and APK v2 signer before and after the checks. The Hold’em binary was retrieved through authenticated official release access. |

<a id="holdem-five-six-seat-web"></a>

## Hold’em browser delivery and adoption

| Hold’em pin | Standard desktop observation |
| --- | --- |
| Published 0.5 | `table.mjs` imports `seat-presentation.mjs`. The module is present in the immutable JAR. The server omits its HTTP route, returns 404 and leaves the setup screen unrendered. |
| 0.7 in the qualification checkout | The module returns 200. One minimum raise at each of five and six seats advances one revision and preserves all seat rectangles. |

Hold’em’s published source still pins 0.5. Adoption of the qualified 0.7 pair belongs to the downstream consumer.

- [Desktop and JVM receipt](../card-table-consumer-adoption/evidence/holdem-five-six-seat-preflight.json) · [Five- and six-seat observations](../card-table-consumer-adoption/README.md#holdem-five-six-seat-preflight) · [Pinned 0.5 HTTP API proof](../web-holdem-pinned-adoption/README.md)

## Package and receipts

- [Runtime JAR](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7.jar) · [SHA-256](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7.jar.sha256)
- [Shared test JAR](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7-tests.jar) · [SHA-256](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7-tests.jar.sha256)
- [Producer manifest](../../../atf-ui-browser/lib/atf-ui-browser-0.7/browser-build.json) · [Consumer qualification](evidence/qualification.json) · [Android APK identity](evidence/apk-identity.json)
