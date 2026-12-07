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
