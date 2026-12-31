# Selectarea și admiterea dovezilor de livrare

## Pe scurt

Selectează responsabilii necesari din diff-ul protejat, apoi admite dovezile originale față de intrări, runtime și limitele de valabilitate. Calificarea și publicarea rămân în ghidul de intrare al livrării.

- [Ghid de intrare](../ATF_ReleaseQualification.md)

## Selecția testelor din diff

Calculați selecția înainte de build, din snapshot-ul copiat de lansatoarele de inventariere.

- Pentru o versiune nouă, baza este ediția curentă din `artifacts/index.json`.
- La reevaluarea unei versiuni reținute, baza este ediția anterioară din același catalog.
- Baza trebuie să fie publicată și calificată, cu inventarul surselor legat prin hash de manifest.

Snapshot-ul `main` versionat în Git este sursa adevărului pentru release. Selecția compară fișierele lui fixate cu inventarul ultimei surse publicate din `artifacts/index.json`; ownership-ul derivă din limitele declarate ale modulelor, nu din numele release-ului sau dintr-o listă aleasă manual.

### Ownership-ul componentelor și reutilizarea dovezilor

O suită se reutilizează numai când receipt-ul ei original a trecut, raportul și inventarul surselor sunt valide, iar toate intrările deținute de acea suită au aceleași hash-uri în candidat. Prin urmare, un modul neschimbat nu se rerulează doar pentru că s-a schimbat alt modul, documentația sau un harness independent.

```mermaid
flowchart LR
    DIFF[Diff candidat] -->|clasifică| OWNER{Owner cunoscut?}
    OWNER -->|un singur pachet| GROUP[Suită proprietară]
    OWNER -->|dependență comună| USERS[Suite dependente]
    OWNER -->|cale necunoscută| ALL[Toate suitele]
    GROUP -->|calculează hash-urile| HASH{Intrări neschimbate?}
    USERS -->|calculează hash-urile| HASH
    ALL -->|refuză implicit| RUN[Rulează suitele selectate]
    HASH -->|dovezi valide| REUSE[Reutilizează receipt-ul și Extent]
    HASH -->|schimbat sau expirat| RUN
    RUN -->|leagă raportul| SEAL[Fixează snapshot-ul candidat]
    REUSE -->|păstrează proveniența| SEAL
```

<details>
<summary><strong>Legendă — ownership-ul suitei și deciziile privind dovezile</strong></summary>

- Fiecare săgeată numește decizia reprezentată.
- Reutilizarea cere în continuare hash-uri de intrări identice și un receipt original valid.

</details>

| Limită de intrare | Regula de selecție |
|---|---|
| Pachet de aplicație declarat în `config/gradle-app-collections.properties` | Rulează colecția proprietară și guvernanța framework-ului; celelalte colecții ale aplicației pot fi reutilizate dacă intrările lor corespund. |
| Nucleu comun al jocului, nume, modulul Android UI, configurația Gradle sau librărie comună | Invalidează fiecare suită care consumă dependența respectivă. |
| Infrastructură Maven, politica release-ului, ownership-ul suitei sau instrumentele de dovezi | Rulează [colecțiile ATF responsabile](ATF_CollectionExecution.md#responsabili-independenți-pentru-componentele-atf); suitele de produs pot fi reutilizate dacă intrările lor nu s-au schimbat. |
| Ghiduri schimbate numai în Markdown sau octeți ai dosarului de release | Rulează responsabilul editorial/payload și orice dependență declarată pentru reguli ori ghiduri de bibliotecă; reutilizează ceilalți responsabili după verificarea hash-urilor. |
| Numai inventarul `config/documentation-editions.json` | Înregistrează `DOCUMENTATION_EDITIONS` ca verificare RAG obligatorie la fiecare evaluare și păstrează dovezile componentelor Maven reutilizabile. Modificările evaluatorului, politicii sau conținutului documentelor păstrează regulile lor de ownership. |
| Cale nouă, necunoscută sau cu ownership ambiguu | Refuză implicit și rulează toate grupurile de componente. |
| Numai `versionCode`/`versionName` | Reutilizează dovezile de produs numai când baza publicată este calificată și reconstrucția exactă demonstrează că înlocuirea celor două valori reface hash-ul original al fișierului de build. Guvernanța rulează în continuare. |

Reutilizarea se decide per suită, nu per release. Un rezultat trecut pentru alt fingerprint al sursei nu este suficient: receipt-ul original trebuie să corespundă hash-urilor intrărilor suitei, octeților Extent, numărului de rezultate și provenienței sursei. Dovezile lipsă, eșuate, expirate sau neconforme selectează o rulare nouă.

Inventarul bilingv nu este o intrare de suită Maven: fiecare evaluare RAG îl verifică și notează această gardă lângă fiecare decizie de reutilizare afectată. Astfel, inventarul documentației rămâne guvernat fără recompilarea testelor de framework care nu au legătură cu schimbarea.

<details>
<summary><strong>Calculează selecția de teste pentru release</strong></summary>

```powershell
$ProjectRoot = (Get-Location).Path
node .\atf-tests\tools\plan-release-tests.mjs $ProjectRoot $SourceSnapshotDir `
  $SourceInputsFile $ReleaseVersion $SelectionFile
```

</details>

Configurați căile specifice mașinii pentru fiecare stație de lucru și păstrați fișierele generate în afara arborelui sursă.

- `WHIST_EVIDENCE_ROOT` selectează rădăcina implicită pentru rapoarte și arhive.
- `WHIST_QUALIFICATION_TEMP_ROOT` selectează spațiul izolat pentru surse, build și directoarele temporare ale suitelor de componente.
- `ANDROID_SDK_ROOT` sau `ANDROID_HOME` identifică Android SDK.
- Dacă variabilele nu sunt setate, dovezile folosesc datele locale ale utilizatorului curent, iar calificarea folosește directorul temporar al sistemului de operare.
- Lansatoarele refuză rădăcini temporare din interiorul unui checkout.

`$SourceInputsFile` este lista ordinală JSON produsă de [Get-AtfSourceInputs.ps1](../../../scripts/Get-AtfSourceInputs.ps1), în afara snapshot-ului și a checkout-ului. `$SelectionFile` este un fișier nou în directorul de lucru extern. Rezultatul arată căile adăugate, modificate și șterse, regula aplicată, suitele obligatorii și selecțiile E2E cerute. [Regulile selectorului](../../../atf-tests/tools/release-test-scope.mjs)

| Rezultat | Acțiune |
| --- | --- |
| Ajutorul RO/EN | Conținutul din `HowToPlay.java` și ghidurile aferente rulează în suita de reguli. Schimbările în ecran, navigare și regulile motorului își păstrează porțile de flux. |
| Schimbare editorială | Rulează guvernanța. Refolosește dovezile compatibile pentru celelalte suite. E2E poate rămâne `NOT_RUN` cu motiv. |
| Schimbare de licitare, masă, scor, profil sau alt flux identificat | Selectează probele native indicate în `requiredE2eGroups`. Testele de componentă rămân obligatorii pentru contractele lor. |
| Cale de produs ori intrare partajată neclasificată | Selectează toate probele de flux prevăzute de selector și verifică perimetrele de componentă. |
| Creștere a versiunii Android | Excepția de E2E se aplică dacă înlocuirea celor două valori `versionName` și `versionCode` reproduce exact hash-ul fișierului de build publicat. Dovezile de componentă se verifică separat pe intrările lor. Mentenanța crește `y`; schimbările de comportament sau de structură cresc `x` și resetează `y` la zero. Majorul `1` cere o actualizare explicită a politicii. |

Sursele testelor unitare din browser rămân în calificarea de componentă. O adăugare în `.gitattributes` se califică drept mentenanță a rapoartelor numai dacă eliminarea regulilor binare gestionate reproduce exact amprenta SHA-256 publicată.

În planul calificării cu `schemaVersion: 2`, păstrați `releaseVersion`, `scope`, `componentGroups` și `userFlowChanged` din selecție.

- Completați `channel`, `declaredPlatforms`, `changeRisk` și `e2e`. Planul poate cere probe suplimentare.
- Pentru `e2e.status: PASS`, enumerați în `e2e.groups` grupurile trecute, inclusiv toate cele cerute de diff.
- Evaluatorul recalculează selecția și blochează legătura cu altă bază, subestimarea unui flux sau omiterea unui grup.

Folosiți selecția calculată la lansarea componentelor. `$PreviousComponentEvidence` indică dosarul cu dovezile disponibile pentru reutilizare.

<details>
<summary><strong>Pornește grupurile de componente selectate</strong></summary>

```powershell
$Selection = Get-Content -LiteralPath $SelectionFile -Raw | ConvertFrom-Json
.\scripts\run-component-suites.ps1 -SourceRoot $ProjectRoot -PinnedSourceInputs $SourceInputsFile `
  -Groups $Selection.componentGroups -ReuseFrom $PreviousComponentEvidence
```

</details>

`runComponentGroups` arată suitele afectate față de baza publicată. Lansatorul verifică fiecare dovadă față de sursa ei originală înainte să decidă ce rulează efectiv.


## Contracte vizuale și fluxuri obligatorii

[Registrul contractelor vizuale](../../../atf-tests/tools/visual-change-contracts.mjs) restrânge selecția nativă numai după verificarea octeților sursă înainte și după modificare. Fiecare cale schimbată contribuie cu propriile fluxuri obligatorii; selecția finală este reuniunea lor.

Vezi [matricea contractelor active](../ATF_ReleaseQualification.md#contracte-vizuale-și-fluxuri-obligatorii) pentru responsabilii de componentă și fluxurile native exacte.

- [Admiterea surselor](../../../atf-tests/tools/visual-contract-sources.mjs) reconstruiește baza din commitul Git fixat și verifică ambele valori SHA-256. Conversia uniformă EOL din checkout este admisă numai dacă reproduce hash-ul înregistrat al bazei.
- Tot textul sursă din afara literalilor trebuie să rămână egal. Metodele adăugate, expresiile, numele schimbate, responsabilii lipsă, contractele adăugate sau șterse, textul invalid și octeții sursă indisponibili păstrează toate porțile native.
- Modificările mixte de licitare, persistență, scor, profil și realizări adaugă fluxurile existente. Fișierele runtime necunoscute și binarele schimbate, inclusiv un AAR sau JAR reîmpachetat, păstrează selecția conservatoare.
- Selecția componentelor și reutilizarea dovezilor păstrează limitele existente ale dependențelor. Clasificarea vizuală `PROVEN` dovedește eligibilitatea modificării de literali; nu marchează un test nativ ca trecut.

```mermaid
flowchart LR
    DIFF[Diff fixat] -->|verifică octeții| PROOF[Probă de literali]
    PROOF -->|selectează| VISUAL[Verificare vizuală]
    DIFF -->|nedovedit| FULL[Fluxuri conservatoare]
    VISUAL -->|combină| UNION[Reuniune de fluxuri]
    FULL -->|combină| UNION
    UNION -->|cere| NATIVE[Dovezi APK semnat]
```

<details>
<summary><strong>Legendă: selecție și execuție</strong></summary>

- Fiecare cale este clasificată independent.
- Constantele verificate selectează responsabilii de componentă și verificarea APK-ului semnat; celelalte căi schimbate păstrează propriile fluxuri obligatorii.
- Evaluatorul recalculează selecția și respinge dovezile native omise chiar dacă toate componentele trec.

</details>

[Contractele de componentă](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/VisualContractScopeComponentTest.java) acoperă proba literalilor, modificările mixte, deciziile conservatoare și planificatorul real cu repository-uri simulate. Timpii nativi rămân separați: `e2e.prepare-device`, `e2e.run.<group>` și `e2e.extent-evidence` înregistrează pregătirea profilului, execuția scenariului și validarea dovezilor; numai selecția nu dovedește economii de timp.


## Reutilizarea dovezilor de componentă

Evaluatorul compară fișierele adăugate, șterse și modificate. [Perimetrul suitei](../../../atf-tests/tools/component-evidence-scope.mjs) stabilește ce diferențe pot afecta rezultatul.

- Guvernanța verifică inventarul complet.
- Componentele bibliotecii grafice au perimetru propriu. Modificările în consumatorii de joc permit reutilizarea raportului bibliotecii. Sursele, testele, resursele, configurația de compilare și puntea auditului fac parte din perimetrul acestei suite.
- Modulele Maven independente pot reutiliza rezultate după schimbări limitate la UI Android sau Web dacă dependențele rămân identice. Colecțiile native cunoscute exclud și modulul separat de browser; guvernanța rulează, iar modificările intrărilor proprii, bibliotecilor JVM sau căilor necunoscute cer execuție.
- Colecțiile Gradle ale jocului urmăresc codul și configurația lor compilată; documentația și fișierele exclusiv din alte suite nu le invalidează. Calea necunoscută păstrează decizia sigură `RUN`.

| Decizie | Acțiune |
|---|---|
| `MATCH` | Folosește execuția cu inventar identic. |
| `REUSE` | Păstrează Extent și receipt-ul cu amprenta execuției originale. Toate diferențele sunt în afara perimetrului suitei. |
| `RUN` | Rulează selecția indicată și consultă intrările afectate din verdict. |
| `INVALID` | Recuperează dovezile originale sau execută selecția dacă receipt-ul, proveniența ori raportul nu pot fi validate. |

- `componentEvidenceOrigin` identifică dosarul original din `reports/component/snapshots/{id}/`. Acesta păstrează `source-inputs.json`, `source-provenance.json`, `source-component-run.json` și, când este declarată, lista `release-inputs.json`.
- Pentru un candidat nou, evaluatorul compară catalogul cu inventarul de release al colecției `atf-tests-documentation` sau al colecției monolitice istorice `atf-tests`. Proveniența mai veche fără acest inventar poate susține celelalte suite, conform perimetrului fiecăreia.
- Extent și `execution.json` păstrează calea canonică a suitei și intră în inventarul cu hash-uri al candidatului.
- O rulare agregată cu eșecuri poate furniza dovezi pentru grupurile trecute dacă sursa a rămas stabilă. Fiecare grup obligatoriu trebuie să aibă propria dovadă validată.
- Lansatorul acceptă numai grupuri din catalog. Parametrul -ReuseFrom primește o rulare anterioară de componente sau dosarul reports/component cu receipt-urile originale.
- Planul component-reuse.json indică motivul deciziei și ID-ul snapshot-ului. Păstrați planul, Extent, receipt-ul de execuție și snapshot-ul original la asamblarea candidatului. În manifest, setați componentEvidenceOrigin pentru fiecare grup refolosit și folosiți calea androidComponentsReceipt, relativă la reports/component, pentru poarta Android de componente. [Componente](../../../scripts/README.md)

<a id="resume-with-the-published-baseline"></a>

### Reluarea cu dosarul publicat

Folosește `-ResumeFrom $CandidateAttempt -ReuseFrom $PreviousComponentEvidence` cu același candidat fixat și același catalog. Lansatorul verifică mai întâi încercarea candidatului și consemnează `evidenceSource: FALLBACK` pentru grupurile evaluate folosind a doua sursă.

```mermaid
flowchart LR
    START[Snapshot identic al candidatului] -->|inspectează| STATE{Dovada grupului în încercarea candidatului}
    STATE -->|PASS cu sigiliu valid| KEEP[Preia originalul]
    STATE -->|Eșec sau întrerupere| RETRY[Admite checkpoint-ul invocărilor]
    STATE -->|Grup absent| ARCHIVE[Compară release-ul anterior cu diff-ul]
    ARCHIVE -->|PASS și intrări identice| KEEP
    ARCHIVE -->|Intrări afectate sau dovadă lipsă| RUN[Execută grupul selectat]
    RETRY -->|Capturi Maven admise| FAILS[Execută identitățile rămase]
    RETRY -->|Descoperire încă deschisă| DISCOVER[Descoperă cazurile rămase]
    DISCOVER -->|Adaugă ID-uri din containerele admise| FAILS
    RETRY -->|Checkpoint al invocărilor absent| RUN
```

<details>
<summary><strong>Legendă — Dovezile release-ului și ale candidatului</strong></summary>

- Un grup încercat rămâne legat de rezultatul candidatului. Un PASS din release-ul anterior nu poate înlocui eșecul sau capturile parțiale.
- Pe același snapshot, [reluarea invocărilor](ATF_CollectionExecution.md#invocation-recovery) păstrează capturile PASS statice și când descoperirea cazurilor dinamice a fost întreruptă.
- La o schimbare exclusiv de versiune, reconstruiește exact build-ul ediției anterioare. Dacă ea a calificat deja o dovadă mai veche, verifică hash-urile inventarului originii, ale provenienței, recipisei și raportului. Excepția acoperă numai declarația Android de versiune.
- Reluarea checkpoint-ului 0.28.0 a admis din 0.27.0 opt grupuri Gradle cu 686 de cazuri. Două colecții cu eșecuri ale candidatului au rămas în selecția de recuperare.

</details>

<a id="post-publication-component-provenance"></a>

- Schimbarea pachetului Reporting admite **metodele revizuite** după verificarea recipisei de integrare live, a controlului de consum și a hash-urilor JAR/POM.
- Metodele cu intrări modificate rulează.
- Metodele fără un set de intrări revizuit rulează la această schimbare de pachet.
- O schimbare limitată la versiunea Reporting revalidează consumatorii Maven și fixture-ul Gradle de audit.
- Colecția de validare independentă de renderer își poate păstra dovezile.

### Proveniența componentelor după publicare

- Evaluează reutilizarea componentelor cu furnizorii de dependențe, politica și sigiliile cititorilor din snapshot-ul sursă calificat. Verifică octeții lor față de inventarul sursei calificate înainte de admiterea rapoartelor și a recipiselor originale.
- Aplică aceleași verificări ale sursei înainte și după publicare. O revizie ulterioară a validatorului poate verifica dovezi anterioare pe snapshot-ul calificat al acestora. Un furnizor sau cititor modificat în acel snapshot oprește reutilizarea până la rezolvarea diferenței.
- Citește retenția curentă pe GitHub din catalogul publicat. [Sigiliul dosarului publicat](../../platform/ATF_ReleaseRetention.md#sigilarea-publicării-înaintea-inventarului) verifică fișierele publicate separat de proveniența componentelor.


- LangGraph fixează și referințele Git folosite la verdict. Actualizează referințele și verifică edițiile înainte de a porni graful. O referință schimbată cere o nouă evaluare pe aceleași dovezi sigilate. Colectează inventarul GitHub imediat înainte de verdictul postpublicare.

## Proveniența execuției native și a validatorului

Rapoartele native păstrează APK-ul, commitul execuției, amprenta sursei, scenariul și capturile originale. [Admiterea sursei](../../../atf-tests/tools/android-e2e-provenance.mjs) separă aceste fapte de revizia identificată prin conținut a validatorului Node curent. Validarea nu atribuie chitanței vechi commitul curent.

| Familie de intrări | Frontiera reutilizării |
|---|---|
| APK și runtime | SHA-256 identic al APK-ului și aceeași amprentă a intrărilor Android; schimbările motorului, binarelor native, resurselor ori intrărilor necunoscute cer un flux nou. |
| Scenariu | Selecția fluxului, API-ul, profilul de afișare, matricea adaptivă și intrările native comune rămân identice. O schimbare limitată la `AutoGameReleaseScenario.java` selectează AutoGame și păstrează recipisele originale ale celorlalte fluxuri pentru același APK. |
| Validator | Modulele Node de la primul nivel al directorului uneltelor de release au o revizie observată proprie; schimbarea lor cere validare, nu execuție nativă. Câmpul opțional `validatorRevision` din cererea E2E sau plan fixează această revizie. |
| Raport Extent | Cititorul verifică în tabelul checkpointului numele, valoarea așteptată, valoarea observată și rezultatul din celulele HTML decodate. O valoare schimbată respinge dovada. |
| Metadate editoriale | Documentația și înregistrarea reviziei bilingve se pot schimba fără modificarea identității motorului nativ. |
| Modul exclusiv Web | `atf-ui-browser/` nu face parte din graful build-ului Android. Modificările lui pot păstra probele APK-ului numai cu aceiași octeți APK și intrări native și de scenariu neschimbate. |
| Intrări exclusiv de verificare | Sursele Maven `atf-tests/src/test/` și `atf-validation/src/test/`, plus politica exactă `config/atf-component-dependencies.json`, se pot schimba cu aceiași octeți APK, intrări de build nativ și scenarii neschimbate. Validatorul înregistrează separat admiterea și păstrează octeții și commitul execuției originale. Alte configurații, biblioteci, surse runtime și căi necunoscute rămân conservative. |
| Dovezi originale | Păstrați octeții chitanței, raportului și izolării. Fiecare grup deține `source-provenance.json`; grupurile împart documentul original al intrărilor sursei sub amprenta lui. |

[Contractele de componentă](../../../atf-tests/tools/android-e2e-runtime-scope.test.mjs) verifică separarea browserului de build-ul Android, adăugarea, modificarea și eliminarea intrărilor și resping schimbările native sau necunoscute combinate. Câmpurile originale de amprentă rămân intacte; validatorul curent înregistrează separat `runtimeAdmission`, cu căile schimbate și amprenta Android neschimbată. Selecția fluxurilor obligatorii calculată din diff rămâne neschimbată.

- [Contractul AutoGame](../../../atf-tests/tools/android-e2e-provenance.test.mjs) verifică selecția fluxului și octeții recipisei originale. `scenarioAdmission` consemnează calea modificată și fluxul afectat.

Execuțiile noi înregistrează automat această proveniență. Pentru dovezile mai vechi cu schema 2, exportați din directorul calificat original într-o rulare externă nouă ce conține `e2e-request.json`, apoi importați în candidat. Exportul păstrează octeții originali și reduce reutilizările succesive la snapshot-ul primei execuții.

- `prepare-android-e2e.mjs export <original-edition> <external-run> <group>` pregătește pachetul. `apply-android-e2e.mjs <prepared-candidate> <external-run>` îl validează și importă. Planificatorul și evaluatorul reverifică motorul, scenariul, revizia validatorului, hash-urile payload-ului și capturile originale; dovezile vechi fără proveniență suficientă păstrează decizia conservatoare `RUN`.

- `prepare-android-e2e.mjs inspect <edition> <external-run>` aplică aceeași admitere fără modificări, pentru cererea din acea rulare. Profilul ei verifică consistența dovezii înregistrate; un release nou cere în continuare profilul selectat de RAG. Snapshot-urile lipsă, amprentele falsificate ale validatorului, intrările motorului sau scenariului schimbate și capturile deteriorate blochează reutilizarea.


## Probe native și porți Android

Schimbările vizibile în fluxul utilizatorului cer un E2E focalizat pe acel flux. Pentru catalogul realizărilor, selecția de release deschide ecranul din APK-ul semnat, verifică progresul local și revine la pagina principală; testele de componentă păstrează oracolele pentru praguri, deduplicare și persistența popup-ului.

- Porțile platformei cer receipt-uri legate prin hash pentru componente, build APK, identitate și semnare.
- Stadiul publicat cere dovada descărcării în modul declarat, `AUTHENTICATED` pentru conturile autorizate sau `ANONYMOUS` pentru o copie publică.
- [Verificarea capabilităților lansatorului](../../../scripts/AtfLauncherCapabilities.ps1) acoperă disponibilitatea uneltelor la nivel de componentă. Scripturile fără clasificare păstrează selecția nativă conservatoare.
- Flux neschimbat: E2E poate rămâne `NOT_RUN` cu justificare explicită.
- Flux schimbat: verdictul cere rapoarte E2E trecute.
- `NOT_RUN` nu devine rezultat pozitiv.


## Valabilitatea dovezilor

Politica de calificare citește ora UTC a observației, cu milisecunde și sufixul `Z`. Fereastra se închide exact la termen. Ora lipsă, invalidă sau din viitor blochează folosirea observației pentru o acțiune nouă.

| Dovadă | Fereastră | Când se obține o observație nouă |
|---|---|---|
| Preflight Android | 5 minute de la ultima verificare reușită a ADB, bootului și profilului | Înainte de prima acțiune protejată dacă a expirat sau s-au schimbat lease-ul, serialul, ruta ADB ori profilul cerut. |
| Inventarul GitHub post-publicare | 15 minute de la recitirea stabilă a ramurii, tagurilor și asset-urilor | La expirare sau după orice modificare a catalogului, tagurilor, release-urilor, asset-urilor ori accesului. Rulați din nou colectorul pentru un verdict actual. |
| Preflight GitHub de rotație | 5 minute de la confirmarea descărcărilor și recitirea ramurii și a ultimei ediții | Imediat înaintea retragerii. Respectați `expiresAtUtc` și reluați verificarea dacă starea s-a schimbat. |
| Artefacte și probe fixate prin hash | Fără termen cronologic | Când se schimbă octeții, sursa, scenariul sau identitatea cerută. APK-ul, semnătura, rapoartele, capturile și chitanța unei descărcări istorice păstrează valoarea de audit. |

Verificați ferestrele în [politica executabilă](../../../release-tools/config/release-platform-rag-policy.json). RAG verifică din nou prospețimea inventarului GitHub la finalul evaluării curente și păstrează revalidarea istorică prin verdictul original și dovezile fixate.

Măsurați separat verificarea catalogului din depozit și predarea rapoartelor. Legați ambele măsurători de raportul și rezultatele JUnit originale pentru a compara duratele cu aceeași identitate de execuție. [Dovezile privind durata rotației rapoartelor](../../../artifacts/qualification/report-rotation/README.md)

<a id="web-verdict-evidence"></a>

## Dovezile verdictului Web

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    TAG["Recipisă de publicare"] -->|fixează publicarea| CHECK["Verifică legarea dovezilor"]
    PLAN["Execuție originală și mediu"] -->|fixează observațiile| CHECK
    CHECK -->|admite raportul| RESTORE["Verdict browser"]
    CHECK -->|detectează diferențe| STOP["BLOCKED"]
```

<details>
<summary><strong>Legendă — verdict și dovezi Web</strong></summary>

- `OPEN` păstrează publicarea și observațiile istorice.
- `BROWSER_QUALIFIED` cere recipisa sigilată a testului E2E principal și comparații originale reușite.
- O acțiune Web cu timp depășit înregistrează un pas `FAIL`. Păstrează cauza originală și ultima stare disponibilă din browser, cu momentul observării identificat.

</details>

| Dovadă | Admitere |
| --- | --- |
| Publicare | Recipisă înregistrată cu `PASS`, commit sursă și rularea workflow. Verificați ID-ul buildului când există. Dovada calificată pentru browser leagă și URL-ul. |
| Recipisă browser | `WHIST_WEB_BROWSER_EXECUTION` schema 1 leagă ID-ul raportului, verdictul, commitul validatorului, SHA-256 al raportului și SHA-256 al recipisei de publicare. |
| Execuție originală | Sigilați pașii originali și fiecare comparație așteptată și observată. Înregistrați numele browserului, versiunea, platforma și modul. |

[Validatorul dosarului](../../../atf-tests/tools/web-release-dossier.mjs) · [Dosarul Web păstrat](../../../artifacts/WEB/README.md)
