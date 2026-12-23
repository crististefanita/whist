# Adaptoare pentru operațiile de release

## Pe scurt

Aceste scripturi oferă intrări portabile pentru operațiile de release. Rezolvă checkoutul după propria locație sau prin `-ProjectRoot` / `ATF_PROJECT_ROOT`, apoi apelează proprietarul existent al fiecărei operații. Ele sunt comenzile fluxului de release; comenzile comune de calificare și lansare a suitelor rămân în directorul rădăcină [scripts](../../scripts/README.md).

| Script | Proprietar delegat | Regula de ieșire |
|---|---|---|
| `Invoke-ReleaseRag.ps1` | `atf-tests/tools/evaluate-release-rag.mjs` și `RagAdvisoryGate` | Verdict în afara tuturor intrărilor; doar revizie umană. |
| `Invoke-ReleaseToolsJavaGate.ps1` | Porțile Java din `release-tools` pentru dovezi, verdict și certificat | Directorul de build Maven rămâne în afara checkoutului. Un refuz oprește apelantul. |
| `Build-SignedReleaseApk.ps1` | Modulul aplicației Android Gradle | Construiește dintr-un director de sursă fixat; APK-ul și checksum-ul rămân în afara checkoutului. |
| `Publish-GithubRelease.ps1` | `atf-tests/tools/publish-github-release.mjs` | Jurnal în afara proiectului și candidatului; credențialele rămân în mediul apelantului. |
| `Verify-GithubReleaseDownload.ps1` | `atf-tests/tools/collect-github-release-retention.mjs` | Fișier nou de observație în afara proiectului. |
| `Sync-LocalRelease.ps1` | `atf-tests/tools/verify-release-git-snapshot.mjs` | Chitanță în afara depozitului; se proiectează doar octeții publicați și verificați. |

RAG citește intrările sigilate și scrie o recomandare auditabilă pentru revizia umană. Adaptoarele de build, semnare și livrare verifică fiecare propriile intrări, ieșiri și coduri de terminare.

<a id="compact-candidate-handoff"></a>

## Predarea compactă a candidatului

[Comanda de împachetare](../../atf-tests/tools/README.md#compact-report-store) pregătește candidatul compact într-un dosar extern. Transmiteți dosarul la `-CandidateDirectory` și un director extern existent la `-RestoreRoot`.

```mermaid
flowchart LR
    STORE["Candidat compact sigilat"] -->|reconstruiește fișierele| RESTORE["Restaurare externă"]
    RESTORE -->|verifică dimensiunea și SHA-256| MANIFEST["Manifestul original"]
    MANIFEST -->|admite octeții verificați| RAG["RAG și verificatoarele Java"]
```

<details>
<summary><strong>Legendă — stocare și admitere</strong></summary>

- Pachetul partajează corpurile text Extent identice între rapoarte. Fiecare fișier restaurat are calea și octeții originali.
- Recipisa restaurării identifică dosarul de lucru și manifestul. Verdictul RAG continuă să descrie dovezile canonice.

</details>

```powershell
./release-tools/scripts/Invoke-ReleaseRag.ps1 -CandidateDirectory $compact `
    -RestoreRoot $scratch -SourceDirectory $source -PlanFile $plan -VerdictFile $verdict
```

Lansatorul creează un candidat restaurat nou și așază recipisa restaurării alături. Păstrați candidatul compact și recipisa pentru auditul repetabil. Catalogul și dosarul publicat își păstrează contractul actual de inventar. [Testele lansatorului](../../atf-tests/tools/compact-report-rag-launcher.test.mjs)

## Ordinea calificării

1. Lansatorul comun din rădăcină validează checkoutul, rădăcinile temp/dovezi, proprietarii afectați și intrările sursei fixate înaintea probelor de capabilitate, creării directorului de execuție sau stagingului.
2. Colecțiile de componente și guvernanță selectate rulează prin proprietarii existenți și produc dovezi Extent/JUnit legate de sursă în dosarul extern.
3. `Build-SignedReleaseApk.ps1` construiește din surse fixate și verifică continuitatea semnării. Rulează verificările Android necesare pe APK-ul rezultat.
4. `Invoke-ReleaseRag.ps1` validează dovezile sigilate și planul, apelează evaluatorul comun cu acces doar în citire, apoi verifică verdictul prin poarta Java a modulului.
5. Operatorul revizuiește candidatul cu verdictul `READY_FOR_HUMAN_REVIEW` înainte de publicare. Verificarea descărcării și proiecția locală urmează după publicare.

- `scripts/` din rădăcină deține lansatoarele comune de calificare, Android și laborator de joc.
- `config/` din rădăcină deține politicile și inventarele executabile consumate de mai multe module.
- `atf-tests/tools/` deține motoarele reutilizabile de selecție a suitelor și de dovezi, folosite și de alți proprietari ATF.
- `release-tools/` depinde de aceste interfețe și nu le dublează.
