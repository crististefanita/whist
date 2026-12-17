# Interfața comună pentru jocuri de cărți

## Pe scurt

Whist integrează deja modulul Android comun. Registrul urmărește verificările pe APK și în ceilalți consumatori, limita Unicode a numelui și extinderile care au nevoie de un contract comun. [Contractul bibliotecii](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorități și condiții de închidere

| ID | Ce rămâne | Criteriu de închidere |
|---|---|---|
| UIX01 · UIX02 | Geometria și desenul la consumatori | Pe AAR-ul fixat pentru fiecare joc, compară ancorele, rotunjirile și lizibilitatea la același profil de ecran. Consemnează configurația, regiunea capturată și APK-ul. |
| UIX03 | Tastatură, selecție și focus în ceilalți consumatori | Whist a verificat dialogul nativ în RO/EN. A salvat zece litere din planul multilingv suplimentar, a respins-o pe a unsprezecea și a păstrat numele după repornire. Repetă proba în ceilalți consumatori. [Recipisă](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| UIX04 | Pozițiile și proiecțiile mesei | Urmează [matricea Android](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii) pentru Whist. Pentru fiecare consumator confruntă ordinea locală a locurilor și o mutare legală aplicată o singură dată. |
| UIX05 | Adoptarea widgeturilor comune de scor și istoric | `score` deține conținutul neutru, randarea Android, coloanele măsurate și panourile sincronizate. Păstrați etichetele Whist și Rentz, premiile și acțiunile rândurilor în adaptoare. Calificați derularea nativă, focusul, reluarea și coloanele specifice în fiecare consumator înainte de închiderea parității. [Contractul widgeturilor](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Costul și acceptanța consumatorilor AAR | Comparați buildul din sursă cu AAR pe aceleași intrări. Rulați probele native pe versiunea admisă și păstrați identitatea ei. [Împachetare și consum](../../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum) |

## Controlul comun „Automat”

- Verificați atingerea și spațiul controlului pe APK compact și cu text mărit în ambele limbi. Refacerea antetului păstrează valoarea furnizată de joc, iar o atingere produce o singură intenție. [Contractul antetului](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)
- Păstrați oprirea controlului activ disponibilă cât un răspuns AI este în așteptare. Un executant controlat livrează răspunsul după oprire; revizia și jurnalul comenzilor trebuie să rămână neschimbate.
- Confruntați bifarea la licitație, oprirea la scor, pauza și reluarea în Whist. Verificați separat poziționarea antetului în consumatorul care folosește AAR-ul. [Acceptanța nativă](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii)

Pentru fiecare consumator, atașați la UIX06 coordonata AAR și verdictul nativ pentru antet, chenare și notificări. Criteriul de împachetare și calificare a JAR-ului Web aparține [documentației adaptorului](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare).

## Regresie și livrare

Pentru UIX06, păstrează AAR-ul ori JAR-ul exact și manifestul fiecărui consumator. Compară pe aceleași intrări comportamentul variantei construite din sursă cu cel al pachetului. Atașează verdictul nativ al consumatorului. [Contractul de împachetare](../../../whist-lab-app/atf-card-table-ui/README.md) · [Matricea afișajului](../../testing/components/ATF_DisplayComponents.md)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: UI04-FIRST-DRAW-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: UI04-FIRST-DRAW-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

</details>
