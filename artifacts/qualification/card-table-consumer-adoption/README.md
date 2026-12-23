# Card Table UI 0.3 in Hold’em and Rentz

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
- [Shared library contract](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption)
- [Hold’em native Android controls](#holdem-native-standard-profile)
- [Native table geometry](#native-table-geometry)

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

<a id="native-table-geometry"></a>

## Native table geometry

The qualification covers four seats on Android API 28 at 1080 × 1920, 440 dpi, with English at 100% text size. It uses Hold’em’s signed 0.1.10-based APK as the baseline, the retained Hold’em AAR 0.3 build and the signed Rentz 0.36.6 APK with AAR 0.3.

```mermaid
flowchart LR
    APK["Exact APK"] -->|runs on| DEVICE["Common profile"]
    DEVICE -->|captures| FRAME["PNG and XML"]
    FRAME -->|checks| TABLE["Table geometry"]
```

<details>
<summary><strong>Legend — frame and contract</strong></summary>

- The manifest binds each APK and its AAR. The screen profile and four-seat setup are shared across the captures.
- Matching XML around each PNG identifies the visible table and the active window. The geometry is checked against each game’s own layout rules.

</details>

| Consumer | Qualified scenes | Observed geometry |
|---|---|---|
| Hold’em with AAR 0.1.10 and 0.3 | Preflop and showdown on both APKs, live flop on the signed APK | Seat bounds match across APKs for each corresponding scene. Private cards are 110 × 154 px and board cards are 94 × 132 px, both with 12 px gaps. Winning board cards lift by 11 px at showdown. |
| Rentz with AAR 0.3 | Opening lead and next manual turn in the first Tricks hand | All four seat rectangles stay fixed. The leading 10♠ moves from the eight-card fan to the center, leaving seven cards in the next manual turn. |

The original PNGs supplied 38 raster samples covering faces, fan edges and empty board outlines. Ordinary Hold’em private cards inset 8 px at the top and 0 px at midline. Rentz’s central 10♠ shows a 17 px shoulder inset, a 3 px midline inset and visible black rank ink.

- [Four-seat geometry receipt](evidence/native-table-geometry.json)
- [Shared native table checks](../../../whist-lab-app/atf-card-table-ui/README.md#native-table-verification)

<a id="rentz-five-six-native-layouts"></a>

### Rentz at five and six seats

The signed Rentz 0.36.6 APK with AAR 0.3 ran the opening Tricks hand on standard Android API 28, in English at 100% text size.

| Seats | Opening hand | Card played | Cards before play → next turn |
|---:|---|---|---|
| 5 | 1/40 | 6♠ | 8 → 7 |
| 6 | 1/48 | 3♠ | 8 → 7 |

- Seat anchors held through the legal move and the next human turn. The native center and trick cells matched the plan from the pinned library and Rentz adapter.
- The plan gives 138 × 193 px faces and horizontal gaps of 183–187 px between trick cells. The 15 raster samples cover nine trick faces and six hand faces. The populated six-seat rows had an 11 px paper gap.
- In the sampled trick faces, the paper inset was 17 px on each side near the top and 3 px at midline. Card ranks and suits were legible in all six gameplay frames.

[Five- and six-seat native Rentz receipt](evidence/rentz-aar03-native-five-six-seat-geometry.json)

<a id="holdem-five-six-seat-preflight"></a>

## Hold’em at five and six seats

The JVM projection and the staged Browser 0.7 run exercised a legal raise at five and six seats. The native run on the installed Hold’em APK with AAR 0.3 confirmed seat order and one legal action.

```mermaid
flowchart LR
    GAME["Normal tournament"] -->|maps| TABLE["Physical seats"]
    TABLE -->|identifies| TURN["Active player"]
    TURN -->|submits| MOVE["Legal action"]
    MOVE -->|hands off to| NEXT["Next active seat"]
```

<details>
<summary><strong>Legend — seat order, move and replay</strong></summary>

- The seeded JVM tournament placed the viewer at physical seat 3. Display order started there and wrapped through every other physical seat exactly once.
- One raise of 40 advanced the actor from physical seat 3 to 4, increased the pot from 30 to 70 and conserved chips. Reloading the checkpoint reproduced the entire projection.
- Edge ran at 1280 × 720, DPR 1 and 100% zoom with the staged 0.7 pin. Each real click advanced one revision. Names and seat rectangles stayed fixed in the before and after frames.

</details>

- [Seat order and legal move receipt](evidence/holdem-five-six-seat-preflight.json) · [Web package and adoption](../web-browser-07-shared-package/README.md#holdem-five-six-seat-web)

<a id="holdem-five-six-seats-native"></a>

### Installed Android APK

The retained Hold’em 0.20.0 debug APK with AAR 0.3 ran on standard Android API 28, in English at 100% text size. The pinned core anchors and the dealer, small blind and big blind markers identify the physical seats.

| Seats | Clockwise order from the human player | Next actor after Call |
|---:|---|---|
| 5 | 3 → 4 → 0 → 1 → 2 | Alex |
| 6 | 3 → 4 → 5 → 0 → 1 → 2 | Toma |

- At each table, one tap on `Call · 20` raised the pot from 30 to 50, passed the turn to an opponent and added the human call to the action log.
- The fresh-process resume restored the full table and retained the original human call as play continued.
- A system banner covered the upper seat labels in three PNGs. The paired XML records the full table before the six-seat call and after both resumes.

[Native seat order and legal input receipt](evidence/holdem-aar03-native-five-six-seat.json) · [Four-seat Android geometry](#native-table-geometry) · [Four-seat Rentz input](../rentz-native-table-acceptance/README.md)

<a id="native-unicode-name-editor"></a>

## Native Unicode name editor

The probe uses the system keyboard for ordinary characters and the native Paste action for Unicode. All builds ran on the standard Android API 28 profile at 100% text size.

```mermaid
flowchart LR
    OPEN["Name editor"] -->|focus| INPUT["Selected text"]
    INPUT -->|replace| NAME["Unicode name"]
    NAME -->|save| SAVED["Saved caption"]
    SAVED -->|reopen| RESTORED["Restored editor"]
```

<details>
<summary><strong>Legend — focus, input and persistence</strong></summary>

- In each run, the probe selected `Ana`, pasted `Ștefan` and typed `abcd`. Paired PNG and XML record the selection, the saved caption and the immediate reopen.
- Pressing a further key at the ten-character limit did not change the stored text. The caption and reopened editor agreed after save and after a cold process restart.

</details>

| Build | Language and profile | Qualified outcome |
|---|---|---|
| Signed Hold’em 0.20.0 | EN, four seats | Immediate and cold reopen preserved `Ștefanabcd`. |
| Retained Hold’em 0.20.0 debug APK with AAR 0.3 | RO | The editor showed `Ștefanabcd` on immediate reopen and after restarting the app. |
| Signed Whist 0.35.0 | RO, four seats | Immediate and cold reopen preserved `Ștefanabcd`. |

In the signed APK runs, the cold-home PNG records the saved caption and the cold-editor XML records the reopened text. The cold-editor PNG retained the preceding home frame.

In the AAR 0.3 run, the first typing PNG is black and the cold-editor PNG retains the home screen. The selection PNG shows `Ana` and Gboard. The cold-home PNG and two cold-editor XML snapshots record `Ștefanabcd`.

- [Native Unicode and focus receipt for the signed APKs](evidence/native-unicode-name-editor.json)
- [Native name-editor receipt for Hold’em AAR 0.3](evidence/holdem-aar03-native-names.json)
- [Rentz keyboard and cold restart](../rentz-native-name-acceptance/README.md)
