# Core - joint contracts and mechanisms

## Overview

`atf-core` provides ATF's reusable vocabulary and mechanisms. Use it to compose adapters and executions while keeping application rules in the consumer.

| Need | Starting API |
|---|---|
| HTTP requests, responses, and execution | `ApiRequest`, `ApiResponse`, `ApiTransport`, `ApiExecutor` |
| Configuration captured for a run | `AtfConfiguration`, `ApiSettingsSnapshot`, `AtfRuntimeSnapshot` |
| Strict JSON and sensitive-data redaction | `JsonDocuments`, `SensitiveDataRedactor` |
| Releasing resources in reverse order | `CleanupRegistry` |
| Selective synchronization with baseline verification | `AtfPromotionManifest`, `AtfPromotionGuard` |

## Minimal example

Snippet inside a method that may propagate `IOException`; it constructs the data without sending a request:

```java
import atf.core.http.request.ApiRequest;
import atf.core.http.request.ApiUrlBuilder;
import atf.core.json.JsonDocuments;
import java.net.URI;

var request = ApiRequest.of("GET", "/orders/42");
var url = new ApiUrlBuilder(URI.create("https://example.test/api"))
        .build(request);
var body = JsonDocuments.read("{\"total\":19.90}");
var total = body.path("total").decimalValue();
```

`url` is `https://example.test/api/orders/42`. `JsonDocuments` rejects duplicate keys and trailing content after the document; decimal numbers are not converted through `double`.

## Use in ATF

- Inject an `ApiTransport` into `ApiExecutor`; select the real or mock transport explicitly during composition.
- `HttpClientTransport` and `UrlConnectionTransport` propagate cancellation to the owned operation; the fallback includes the body in the deadline. Cancellation does not prove rollback or authorize replay.
- Reuse the run's configuration snapshot; the oracle, assertions, and business verdict belong to the consumer.
- Keep the original model for comparison; apply redaction and preview limits when publishing diagnostics.
- Core exposes neutral ports; [Console](README.Console.md), [Mock](README.Mock.md), and [Reporting](README.Reporting.md) have distinct roles.

## Verification of use

| Action | Observable result |
|---|---|
| Compile the snippet with JDK 21 and the dependencies declared in the POM. | Types and methods resolve from the selected binary delivery. |
| Execute the snippet. | The URL combines the request base and path; `total` equals `19.90` numerically as a `BigDecimal`. |
| Supply duplicate JSON keys or content after the root value. | Parsing rejects the document without accepting a partial result. |

The example constructs local data; it sends no HTTP request. Verify transport separately through the explicitly selected real or mock adapter.


Core/API/module discovery checks the nearest directory and its config child before walking upward; root files and explicit overrides retain priority.

## Selected publication

| Evidence | Current selection | Scope |
|---|---|---|
| Physical pair | [Core c6 JAR](atf-core-1.0.0-c6.jar) and [standalone POM](atf-core-1.0.0-c6.pom) | Exact bytes recorded in [provenance](library-provenance.json) |
| Producer qualification | 313 native checks, source-free consumer and repeatable binary build | Selected Core publication |
| API signatures | c5: 883; c6: 898; removed: 0 | Existing binary surface retained |

Signature comparison establishes the retained API surface; it does not prove every behavior. Console c3 and Mock m3 retain their immutable Core c5 POM declarations. The consumer permits their exact reviewed c5-to-c6 substitutions, documented in the [governance contract](../docs/governance/ATF_Governance_Library.md#enrolled-quality-report-policy).

---

The Core pair is an external binary pinned in the POM and provenance register. This guide owns the locally consumed contract; report an incompatibility with the version, hash, minimal snippet and observed result. [Local procedure](README.md#maintenance-and-feedback)

<a id="shared-library-source"></a>

> **Library source:** [Core · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Core.md).
> This project’s POM, provenance and tests define the consumed version and local acceptance.
