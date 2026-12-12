# Acoperirea testelor Java

## Pe scurt

JaCoCo înregistrează bytecode-ul executat de o selecție explicită de teste. Folosiți contoarele pentru a localiza deciziile care merită revizuite, apoi examinați aserțiunile care stabilesc comportamentul așteptat.

| Contor | Întrebare de revizie |
|---|---|
| Instrucțiune | Ce operații a executat această selecție de teste? |
| Linie | Ce linii de cod necesită o verificare mai atentă? |
| Ramură | Ce rezultate ale expresiilor `if` sau `switch` a atins selecția? Dacă numitorul lipsește, indicatorul nu se aplică. |

Tratarea excepțiilor este în afara [contorului JaCoCo pentru ramuri](https://www.jacoco.org/jacoco/trunk/doc/counters.html). Verificați tipul excepției, cauza și aserțiunile de recuperare împreună cu aceste contoare.

## Rularea unei cohorte selectate

[Profilul Maven de acoperire](../../pom.xml) atașează un agent la un singur proces Surefire reutilizat în fiecare modul, conform modelului folosit în proiect. Motorul Gradle păstrează [propria sarcină de acoperire](../../whist-lab-app/game-core/build.gradle).

<details>
<summary><strong>Măsoară acoperirea testelor selectate</strong></summary>

```powershell
mvn -Pcoverage-audit -pl atf-tests -am "-Dtest=$testSelector" '-Dsurefire.failIfNoSpecifiedTests=false' verify
```

</details>

- Rulați dintr-o copie externă nouă a surselor. Păstrați pentru fiecare cohortă selectorul exact, identitatea sursei și rezultatele JUnit.
- Păstrați `target/coverage/jacoco.exec` și `target/coverage/report` pentru fiecare modul Maven executat. XML și CSV susțin comparația, iar HTML permite consultarea rezultatelor.
- Comparați aceiași octeți ai claselor de producție, aceleași nume de clase și metode și aceleași contoare. Păstrați referința înainte de următoarea cohortă.
- Marcați măsurarea ca incompletă dacă lipsesc date, dacă diferă clasele sau dacă selecția testelor este neașteptată. Măsurați separat procesele JVM copil dacă intră în comparație.

## Alegerea nivelului de testare

| Dovadă de păstrat | Nivel adecvat |
|---|---|
| Decizie pură sau comportament al analizorului cu intrări controlate și o aserțiune directă | Testele unitare acoperă matricea de cazuri. |
| Conectarea componentelor, limite de serializare, rezultate de proces sau adaptoare care colaborează | Componentele păstrează un contract restrâns, demonstrat în Extent. |
| Comportament real în browser, Android sau pe o platformă nativă | Scenariile de platformă păstrează verificările care necesită acel mediu de execuție. |

- Comparați candidatul unitar cu aceleași surse și cu testele de componentă originale, apoi verificați fiecare așteptare pozitivă și negativă păstrată.
- Păstrați cazurile care demonstrează limita verificată, inclusiv cauzele originale ale erorilor și efectele secundare observabile. Paritatea acoperirii singură nu demonstrează paritatea funcțională.
- Verificați la nivel unitar diagnosticul pentru clase lipsă și admiterea raportului nativ corectat. Păstrați codul de ieșire al producătorului, metadatele invocării și actualitatea raportului în componenta CLI auditată.
- Păstrați [observațiile analizei statice](source/ATF_StaticAnalysis.md), măsurătorile de acoperire și comparațiile Extent în formatele lor de dovadă.
- Înregistrați lacunele care cer intervenție în [feedback-ul de guvernanță](../feedback/ATF_Governance.md#analiza-statică-nativă).

[Indexul guvernanței](README.md) · [Strategia de testare](../testing/ATF_TestingGuide.md)
