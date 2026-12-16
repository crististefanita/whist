# Calificarea costului AI

## Pe scurt

Colecția JVM opțională măsoară costul unei decizii de licitare sau de joc. Latența Android și performanța strategică au proceduri proprii de calificare. [Colecția `cost`](../testing/execution/ATF_Collections.md)

| Domeniu | Intrare declarată |
|---|---|
| Acoperire | Normal, Hard și jucătorul independent, la patru jucători și mâini de 2–8 cărți. |
| Observație | O sesiune reală și comenzile legale generează fiecare poziție. Politica primește mâna proprie și faptele publice. Distribuția completă rămâne în fixture-ul testului. |
| Profil de măsurare | Fixează înaintea execuției seedurile, apelurile de încălzire, repetările și limitele pentru lucru, timpul CPU al firului și timpul total. [Profil](../../config/whist-ai-cost-profile.json) |

| Responsabil | Responsabilitate |
|---|---|
| `CostProfile` | Validează profilul o singură dată și fixează SHA-256. Refuză domeniile incomplete, conversiile implicite, depășirile numerice și limitele nepozitive. [Sursa profilului](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostProfile.java) · [Componentele profilului](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostProfileTest.java) |
| `CostPlayer` | Adaptează ambele API-uri de decizie și păstrează diagnosticul de lucru când execuția se oprește. |
| `CostChecks` | Verifică legalitatea acțiunilor și limitele structurale. |
| `AiCostQualificationTest` | Măsoară decizia și scrie rezultatul extern. Atașează eroarea de publicare la eroarea de calcul când apar ambele. |

## Fluxul măsurării

```mermaid
flowchart LR
    PROFILE[Profil copiat] -->|fixează limite| FIXTURE[Poziție legală generată]
    FIXTURE -->|proiectează| PUBLIC[Mână proprie și fapte publice]
    PUBLIC -->|încălzește JVM| WARMUP[Decizie de referință]
    WARMUP -->|repetă cu măsurare| MEASURE[Decizie instrumentată]
    MEASURE -->|verifică| CHECK[Legalitate, identitate și limite]
    CHECK -->|păstrează extern| RESULT[Rezultat și mediu]
```

<details>
<summary><strong>Legendă — limitele măsurării</strong></summary>

- Pregătirea jocului, încălzirea JVM și publicarea au loc în afara intervalului măsurat.
- Măsurarea acoperă proiecția observației, apelul deciziei și capturarea contoarelor.
- Acțiunea măsurată trebuie să coincidă cu decizia de încălzire fără instrumentare. Regulile jocului stabilesc independent legalitatea.
- Rezultatul consemnează numai observația permisă.

</details>

Pozițiile acoperă prima și ultima licitație, deschiderea levatei, răspunsul în levată și finalul mâinii. La două cărți, finalul coincide cu deschiderea și este omis. Fixture-ul pregătește pozițiile prin joc legal determinist, independent de politicile AI și de corpusul extern.

## Unități și limite

| Măsură | Semnificație și limită |
|---|---|
| `workUnits` | Puncte cooperative de control numărate de implementare. |
| `SAMPLE` / `WORLD` | Apeluri de eșantionare și lumi fezabile evaluate. Enumerarea poate găsi lumi fezabile independent de eșantionare. |
| `MATCHING` | Pași de alocare fezabilă în motor, limitați de pozițiile rămase și cărțile necunoscute. |
| `REJECTION` / `FEASIBILITY` | Încercări de respingere și verificări de fezabilitate în jucătorul independent. |
| `ENUMERATION` | Pași de enumerare finită, inclusiv pregătirea dovezilor. |
| `ROLLOUT` | Cărți jucate de modelul de continuare. Limita depinde de lumi, alternative și cărțile rămase. |
| `ENDGAME` | Noduri de căutare într-o lume ipotetică. Rezultatul se aplică acelei lumi. |
| `PROOF` | Noduri de demonstrație expandate în domeniul finit admis și bugetul declarat. |
| Timp CPU al firului | Timpul CPU al firului deciziei. Calificarea necesită ceasul `ThreadMXBean`. |
| Timp total | Durata observată, inclusiv așteptarea planificării de către sistem, cu limită de protecție separată. |

Testul de calificare verifică independent limitele structurale și profilul măsurat. Contoarele izolate pe fir păstrează seedul aleator și funcția de utilitate. Limita de lucru se aplică atunci când decizia rulează într-un context explicit de măsurare. [Testul de calificare](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/AiCostQualificationTest.java) · [SearchWork](../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/simulation/SearchWork.java) · [PlannerControl](../../whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/PlannerControl.java)

## Anulare, epuizare și rezervă

| Situație | Comportament obligatoriu |
|---|---|
| Bugetul demonstrației epuizat | Păstrează alternativa legală cu `certified=false`. |
| Limita de lucru atinsă | Aruncă `LimitExceeded` cu motivul `WORK_LIMIT` și păstrează eroarea inițială. |
| Firul deciziei întrerupt | Aruncă `CancellationException` și păstrează marcajul întreruperii și motivul `INTERRUPTED`. |
| Contextul de măsurare închis | Îngheață contoarele și elimină limita firului înaintea următorului apel. |

`NONE` este motivul neutru al controlului de măsurare. Un rezultat pozitiv cere o decizie legală completă, identică cu referința și încadrată în toate limitele. Contextele imbricate și închiderea de pe alt fir sunt refuzate.

## Interpretare și guvernanță

Rezultatul consemnează profilul, versiunea Java, VM-ul, sistemul, arhitectura, procesoarele, heap-ul și fiecare măsurare. Inventarul surselor leagă observațiile de codul executat. O execuție eșuată sau întreruptă își păstrează starea, diagnosticul și limitele inițiale.

- **JVM.** Pozițiile și mediul declarat definesc domeniul costului măsurat.
- **Android.** Califică latența, consumul bateriei și răspunsul firului pe dispozitivul țintă.
- **Strategie.** Folosește surse înghețate și criterii pe rol, adversar și loc la masă. [Evaluare rezervată](../learning/README.md)

[Componente AI](../testing/components/ATF_AiComponents.md) · [Colecții](../testing/execution/ATF_Collections.md) · [Criterii deschise](../feedback/ATF_Ai.md)
## Măsurarea pereche a regulii de zero

```mermaid
flowchart LR
    W["Încălzire pe o sămânță separată"] -->|pornește| N["Distribuții naturale"]
    W -->|pornește| C["Prefix advers legal și controlat"]
    N -->|compară| P["Aceeași distribuție cu zero dezactivat și activat"]
    C -->|compară| P
    P -->|reține| J["Un JSON pentru fiecare pereche"]
    J -->|agregă| S["Sinteză pe lot și dificultate"]
```

<details>
<summary><strong>Legendă: două loturi, aceeași distribuție în fiecare pereche</strong></summary>

- Încălzirea și prefixul controlat preced măsurarea.
- Raportul păstrează numitorii separat pentru lotul natural și locurile țintite.

</details>

| Indicator | Interpretare |
|---|---|
| Ocazie | Decizie eligibilă a politicii. O alegere reține numărul de levate țintit. Alegerile consecutive ale aceluiași loc în aceeași mână arată schimbările de țintă. |
| Conversie | Totalul brut zero devine 500 în brațul activ. Brațul dezactivat arată de câte ori aceleași distribuții duc la zero brut. |
| Clasament | Compară poziția finală a aceluiași loc între brațe. |
| Latență | Nanosecundele de căutare JVM pe loc, împărțite la deciziile măsurate. Păstrează diferențele pereche și timpii deciziilor cu mai multe ținte. Încălzirea și prefixul controlat sunt în afara eșantionului cronometrat. |

- Folosește [evaluatorul pereche](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPairedMatchTest.java) cu patru distribuții per celulă. O celulă combină o schemă românească și un număr de jucători de la trei la șase. Fiecare ordine a brațelor apare atât cu seriile pornite, cât și cu ele oprite. Locul țintit din lotul controlat alternează între Hard și Normal. Păstrează-i rezultatele separat de celelalte locuri controlate și de lotul natural.

- Rulează `:game-core:zeroMatchPairedTest` de două ori, cu intervale distincte de semințe și directoare de ieșire goale. Transmite `whist.zero.firstSeed`, `whist.zero.repeats=4`, `whist.zero.output` și `whist.zero.pressure=false|true` ca proprietăți de proiect Gradle. Păstrează JSON-urile pereche și raportul testelor trecute lângă identitatea sursei evaluate. [Instrumentul de sinteză](../../whist-lab-app/ai-lab/tools/qualification/zero-match-summary.mjs) primește directorul și sămânța naturală, apoi directorul și sămânța controlată și o cale JSON de ieșire nouă. Verifică matricea și înregistrează amprentele intrărilor.

- Interpretează rezultatele în limitele distribuțiilor admise și ale profilului JVM. Conversia controlată măsoară comportamentul după intervenție. Latența nativă și progresul strategic au calificări proprii.

- Calificarea a folosit 32 de perechi naturale și 32 controlate. Tabelul arată locurile cu cel puțin o ocazie din totalul observat și conversiile la 500. Rândurile controlate includ doar locurile țintite. [Amprentele surselor, loturile și distribuțiile de latență](../../whist-lab-app/ai-lab/evidence/zero-match-20261215.json)

| Lot și dificultate | Locuri cu ocazii | Conversii | Clasament mai bun / egal / mai slab |
|---|---:|---:|---:|
| Natural · Normal | 3/112 | 3 | 3 / 104 / 5 |
| Natural · Hard | 0/32 | 0 | 0 / 29 / 3 |
| Controlat, locuri țintite · Normal | 9/16 | 6 | 6 / 9 / 1 |
| Controlat, locuri țintite · Hard | 5/16 | 2 | 2 / 14 / 0 |

În lotul natural au fost șase căutări cu mai multe ținte. La locurile țintite din lotul controlat au fost 45. Sinteza păstrează numitorii deciziilor și latențele pereche p50/p95 pentru fiecare grup.
