# Card Table 0.3 in Hold'em

## Overview

The published Hold'em source tree pins `ro.cardtable:card-table-ui:0.3` in its Android consumer. The AAR and the production receipt are byte-identical to those retained in the signed Rentz release dossier.

```mermaid
flowchart LR
    P["Pinned Whist commit"] -->|supplies source text| M["Exact reconstruction"]
    J["Published source JARs"] -->|witness line endings| M
    M -->|reproduces 81 input hashes| R["Version 0.3 manifest"]
    R -->|matches published receipt| H["Holdem Android consumer"]
    R -->|matches published receipt| T["Rentz Android consumer"]
```

<details>
<summary><strong>Legend — source materialization and consumers</strong></summary>

- The exact export fingerprint covers 81 production inputs from Whist 5d41b45b. The published source JARs witness a single LF amid CRLF endings in each of the three previously divergent files.
- The verifier applies those line endings to the immutable Git blobs, then matches the raw bytes to both consumer receipts. It rejects all 16 negative controls.
- The package, native controls and build-cost comparison each have their own evidence.

</details>

All 13 pinned files across the three coordinates match Rentz. The 95,564-byte AAR matches the expected SHA-256, and the verifier rejected a one-byte mutation.

- [Exact source reconstruction](evidence/card-table-0.3-source-materialization.json)
- [Package receipt](evidence/holdem-card-table-0.3.json)
- [Shared library contract](../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption)
- [Hold’em native Android controls](#holdem-native-standard-profile)

<a id="source-versus-aar-build-cost"></a>

## Source and AAR build cost

The same Hold’em Android consumer and 81 verified producer inputs bound both build paths. Each measured run assembled the same application variant with the cached toolchain.

```mermaid
flowchart LR
    C["Same consumer and inputs"] -->|includes release projects| S["Build from source"]
    C -->|resolves pinned release artifacts| A["Build with AAR"]
    S -->|assembles| O["Same APK variant"]
    A -->|assembles| O
```

<details>
<summary><strong>Legend — comparable build paths</strong></summary>

- Source builds the library from the reconstructed producer inputs. AAR uses the pinned Card Table Android package and core dependency. The name-policy dependency stays fixed.
- Intervals cover the complete offline Gradle command. Each arm uses warmed dependencies and a warmed daemon. Build and configuration caches are disabled in both arms.
- Each pair includes clean outputs, an unchanged repeat and the same app-only edit. The receipt retains both classpaths and the APK comparison.

</details>

| Clean pair and order | Source | AAR | Source − AAR |
| --- | ---: | ---: | ---: |
| 1 · AAR → Source | 21.20 s | 31.20 s | −9.99 s |
| 2 · Source → AAR | 18.34 s | 12.45 s | +5.88 s |

| Phase | Median source | Median AAR | Source − AAR |
| --- | ---: | ---: | ---: |
| Clean outputs | 19.77 s | 21.82 s | −2.05 s |
| Unchanged repeat | 4.46 s | 4.25 s | +0.21 s |
| App-only edit | 4.63 s | 4.13 s | +0.50 s |

The clean build with the shorter time changed between the two pairs. The admitted APKs agree on manifest bytes, resources and signer. DEX partitioning and generated helpers differ.

- [Build cost and resolution receipt](evidence/card-table-0.3-source-vs-aar-cost.json)

<a id="holdem-native-standard-profile"></a>

## Hold’em on the standard Android profile

Two Hold’em 0.20.0 builds ran a normal four-seat tournament on Android API 28 at the standard display scale. The released APK uses Card Table UI 0.1.10. The retained debug APK uses the pinned Card Table UI 0.3 AAR.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    SETUP["Game setup"] -->|opens| TABLE["Table header"]
    TABLE -->|toggles| AUTO["Auto play"]
    TABLE -->|settles| SCORE["Hand score"]
    SCORE -->|shows| NOTICE["Achievements"]
    NOTICE -->|returns to| SCORE
```

<details>
<summary><strong>Legend — native controls and in-app progress</strong></summary>

- The setup checkbox switched the win-chance readout. In Hand 1, the shared Auto play checkbox turned on and off by touch and kept its 235 × 132 px target.
- The first showdown earned the in-app achievement. Close returned to the same settlement, and Hand 2 began with Auto play unchecked and the win-chance readout present.
- Native PNGs are bracketed by accessibility XML. Two setup captures of the released APK include a temporary launcher banner above the measured checkbox. Each run restored the original Owner inventory.

</details>

| Build | Standard-profile checks |
| --- | --- |
| Released APK · Card Table UI 0.1.10 | Header placement, setup checkbox, in-hand toggle and earned achievement dialog confirmed. |
| Retained debug APK · Card Table UI 0.3 | The same sequence passed on the separately identified APK from the packaged build. |

[Standard Android evidence](evidence/holdem-native-standard-profile.json)

[Card Table UI 0.3 native evidence](evidence/holdem-aar03-standard-profile.json)

[Rentz in-app achievement notice](../rentz-native-table-acceptance/README.md#rentz-native-achievement-notice)
