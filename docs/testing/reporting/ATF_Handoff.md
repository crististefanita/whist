# Predarea și acceptarea rezultatelor Android

## Pe scurt

Arhiva externă identifică separat execuția originală, republicarea offline și decizia de acceptare.

## Fluxul publicării

```mermaid
flowchart LR
    INPUT["Descriptor explicit și dovezi originale"] -->|alimentează| CHECK["Verificarea identității, integrității și scopului efectiv"]
    CHECK -->|dovezi sau motivul absenței| RECORD["Înregistrare imuabilă"]
    RECORD -->|încercare încheiată mai recent| ATTEMPT["Ultima încercare"]
    RECORD -->|rezultat mai recent și acceptat pentru scop| ACCEPTED["Ultimul rezultat acceptat"]
    ATTEMPT -->|alimentează| INDEX["Index de navigare"]
    ACCEPTED -->|alimentează| INDEX
```

<details>
<summary><strong>Legendă: publicare și acceptare</strong></summary>

- Descriptorul leagă invocarea JUnit nativă, aplicația și HTML-ul original. Pentru o încercare fără HTML, păstrează motivul și dovezile disponibile pentru acel rezultat.
- Arhiva ordonează pointerele după momentul încheierii și folosește identificatorul rulării la egalitate. Republicarea unei rulări mai vechi păstrează momentul original al încheierii.
- O încercare eșuată ori refuzată poate actualiza pointerul de încercare. Pointerul de acceptare cere acoperirea completă a scopului, verificări trecute și o revizie vizuală consemnată.
- Indexul oferă legături către deciziile arhivate și către ultima execuție auditată.

</details>

## Contractul descriptorului

| Grup | Responsabilitate |
|---|---|
| Identitate | Identificatorul rulării și al sursei originale, pachetul, scenariul și scopul cerut/efectiv. |
| Execuție | Verdictul original, începutul și sfârșitul cunoscute, baza temporală și limitele. |
| Aplicație și surse | Identitatea APK-ului instalat, instantaneul surselor și bibliotecile identificate în classpath. |
| Conținut | Hash-ul HTML, manifestul, checkpoint-urile și asocierea acțiunilor, observațiilor și comparațiilor. |
| Revizie | Verificările cerute de scop și confirmarea auditului legată de hash-ul exact al HTML-ului. |

## Identitate și momentul măsurării

| Moment | Ce poate atesta înregistrarea |
|---|---|
| Execuția originală | Verdictul și durata JUnit, identitatea observată a aplicației și checkpoint-urile capturate. Marcați explicit lipsa observațiilor. |
| Publicarea raportului | Publicatorul Android calculează hash-ul și citește textul asociat în aceeași operație. |
| Revizia offline | Hash-ul unui JAR din classpath obținut acum intră în `sha256AtOfflineReview`. Câmpul de execuție rămâne necompletat când hash-ul lipsește din captura originală. |
| Republicarea offline | Înregistrarea păstrează rularea-sursă și identifică publicarea drept `OFFLINE_REPUBLICATION`. |

[Implementarea predării offline](../../../atf-test-android/tools/whist_ui_handoff.py)

## Spații de nume externe

| Locație | Rol |
|---|---|
| `whist-lab/runs/<runId>` | Dovezile arhivate și fișierul `metadata.json` pentru înregistrarea unei rulări. |
| `whist-lab/scopes/<scope>/latest-attempt.json` | Cea mai recentă încercare încheiată pentru acel scop, inclusiv una eșuată sau refuzată. |
| `whist-lab/scopes/<scope>/latest-accepted.json` | Cel mai recent rezultat acceptat pentru acel scop. |
| `public-trace.json` | Export opțional pentru reluare, cu observațiile jucătorului și datele oracolului separate, disponibile după joc. |
| `indexes` | Navigarea generată către ultima execuție auditată. |

## Invariante operaționale

- Transmiteți explicit rădăcina arhivei. Păstrați fișierele de lucru și indicii generați în afara checkout-ului.
- Reimportați același identificator de rulare doar cu dovezi și metadate identice. Arhiva le verifică pe ambele când înregistrarea există deja.
- Publicați sub un singur lock și înlocuiți atomic fiecare fișier-pointer. Păstrați vizibile scopul cerut, scopul efectiv și pachetul.
- Țineți datele oracolului de după joc în afara API-ului jucătorului. Păstrați indicii generați separat de README-urile editoriale.

## Livrabil compact și excepții

```mermaid
flowchart LR
    ORIGINAL["Dovezi capturate și checkpoint-uri asociate"] -->|completează| INLINE["HTML autonom cu valori integrale și fișiere PNG"]
    INLINE -->|trece prin| REVIEW["Verificări de integritate și acces la HTML-ul detașat"]
    REVIEW -->|copie identică inclusă în raport| REMOVE["Duplicat care poate fi eliminat"]
    REVIEW -->|dovadă unică sau scop separat| KEEP["Păstrare cu motiv și identitate"]
```

<details>
<summary><strong>Legendă: ce trebuie să conțină raportul</strong></summary>

- Includeți valorile integrale folosite pentru verdict, comparațiile, observațiile și capturile disponibile la checkpoint-ul care le deține.
- Verificați identitatea octeților și accesul offline din HTML-ul detașat înainte de a elimina o copie inclusă în raport.
- Păstrați anexele unice ale rulărilor istorice și materialul de diagnostic cu scop declarat. Indicați explicit în feedback orice dependență încă deschisă.
- Folosiți indexul și manifestul de integritate pentru a localiza și verifica dovezile. Păstrați în raport dovezile obligatorii.

</details>

| Producător | Ce intră în livrabil |
|---|---|
| [Publicatorul Android](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisher.java) | PNG-uri inline, manifestul și textele capturate acceptate, asociate checkpoint-ului sau rulării relevante. |
| [Suitele de componentă migrate](../components/ATF_DisplayComponents.md#familii-care-folosesc-același-audit) | Datele de intrare și comparațiile capturate. Selecțiile fără adaptor își păstrează scopul distinct de audit. |
| [Publicatorul Web](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) | Observațiile originale din browser și imaginile lor inline. Comparația Android cere dovezi pereche de pe dispozitiv. |

[Contractul auditului detașat](ATF_Audit.md)

O probă offline a evaluat referințele interne pentru corpurile de raport identice octet cu octet, verificând proprietarii și valorile originale. [Dovezile referințelor în raportul detașat](../../../artifacts/qualification/report-body-references/README.md)

Proba pe raportul detașat verifică textul integral, verdictele comparațiilor și fiecare PNG original deschis din checkpointul său. [Dovezile capturilor și ale raportului detașat](../../../artifacts/qualification/compact-checkpoint/README.md)

Pentru exportul Extent opțional, transmiteți `-Datf.game.report.presentation=compact` procesului care rulează `GameReportSession`. Sesiunea păstrează raportul canonic și scrie un HTML autonom la `compact/<SHA-256 canonic>/<numele raportului>`, relativ la directorul lui. Rezumatul arată dimensiunile pe categorii, iar fiecare observație păstrează textul integral. [Calificarea exportului compact în producție](../../../artifacts/qualification/component-compact-report/README.md)

Pentru stocarea unui candidat sigilat, predarea compactă partajează câte un corp text per SHA-256 între rapoartele Extent din dosar. RAG restaurează HTML-ul canonic înainte de admitere. [Predarea compactă a candidatului](../../../release-tools/scripts/README.md#compact-candidate-handoff)

<a id="component-release-recovery"></a>

## Recuperarea componentelor pentru release

```mermaid
flowchart LR
    ATTEMPTS["Rulare inițială și reluare în zona temporară"] -->|selectează invocările acceptate| MERGE["Raport final al componentei"]
    ATTEMPTS -->|sigilează checkpointul și digesturile| RECEIPT["Recipisă de recuperare"]
    MERGE -->|verifică rezultatul exact| RAG["Dosar de release"]
    RECEIPT -->|leagă sursa și deciziile| RAG
```

<details>
<summary><strong>Legendă — dovezi de recuperare și diagnostic</strong></summary>

- Raportul Extent acceptat și recipisa de execuție identifică rezultatul final complet.
- Checkpointul de recuperare și recipisa de reparare a sursei, dacă există, leagă decizia pentru fiecare invocare. Recipisa de execuție consemnează hash-urile rapoartelor HTML inițial și de reluare păstrate în zona temporară.
- Publică fișierele declarate de recipisa de recuperare. Păstrează directorul de lucru <code>attempts/</code> în zona temporară externă. [Retenția release-urilor](../../platform/ATF_ReleaseRetention.md#compact-published-evidence)

</details>

## Citirea rezultatelor consemnate

| Arhivă | Scop verificat | Unde se verifică |
|---|---|---|
| APK semnat | Recipisele Android identifică buildul, fluxul selectat, profilul dispozitivului și capturile de la checkpoint-uri. | [Auditul livrării](../../../artifacts/README.md#parcurgerea-auditului) |
| Scenariul Web la masă | Recipisa browserului identifică rendererul, viewportul, scara paginii și tranzițiile capturate. | [Indexul Web E2E](../../../artifacts/WEB/e2e/README.md) |
| Raportul opțional de reguli | Profilul vine din configurația meciului original și din totalurile observate. Raportul afișează numele trasei și amprenta SHA-256. | [Generatorul de reguli](../../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java) |
| APK și Chrome pe același dispozitiv | Dosarul Web arhivat păstrează deschisă acceptarea comparației native pereche. | [Criteriile comparației](../../feedback/ATF_Platform.md#web-adapter-qualification) |

## Implementări și limite

| Implementare | Contract și limită |
|---|---|
| [whist_ui_handoff.py](../../../atf-test-android/tools/whist_ui_handoff.py) | Republică offline dovezi existente, pe baza descriptorului și a rădăcinii explicite a arhivei. |
| [WhistExtentFeedback](../../../atf-test-android/src/main/java/atf/android/whist/evidence/WhistExtentFeedback.java) | Actualizează indexul extern de navigare după audit. Acceptarea rezultă din înregistrarea scopului și pointerul său. |
| [Componentele predării](../../../atf-test-android/tools/test_whist_ui_handoff.py) | Verifică importul imuabil și pointerul de acceptare după un eșec ulterior sau după republicarea unei rulări mai vechi. |

[Arhitectura publicării](README.md) · [Contractul Android](ATF_Android.md) · [Calificarea resurselor de raportare](ATF_Presentation.md#consumer-resource-envelope)
