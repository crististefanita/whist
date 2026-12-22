# Interfața comună pentru jocuri de cărți

## Pe scurt

Registrul urmărește acceptanța nativă rămasă a interfeței Android comune și în ceilalți consumatori, inclusiv introducerea numelor Unicode. [Contractul bibliotecii](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorități și condiții de închidere

| ID | Ce rămâne | Criteriu de închidere |
|---|---|---|
| UIX01 · UIX02 | Geometria și desenul la consumatori | Pe AAR-ul fixat pentru fiecare joc, compară ancorele, rotunjirile și lizibilitatea la același profil de ecran. Consemnează configurația, regiunea capturată și APK-ul. |
| UIX03 | Tastatură, selecție și focus în scenariile rămase la consumatori | Califică dialogurile, profilurile de limbă și limitele de nume rămase la consumatori. [Proba Whist pentru limita numelui](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) · [Tastatura și repornirea Rentz](../../../release/rentz-native-name-acceptance/README.md) |
| UIX04 | Pozițiile și proiecțiile mesei | Consultă [dovezile Whist și verificările amânate](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii). Verifică ordinea locurilor și o mutare legală în configurațiile rămase la consumatori. [Ordinea locurilor și mutarea Rentz](../../../release/rentz-native-table-acceptance/README.md) |
| UIX05 | Adoptarea widgeturilor comune de scor și istoric | Califică derularea verticală și focusul prin servicii de accesibilitate. Verifică reluarea, coloanele specifice și etichetele, premiile și acțiunile definite de adaptor pentru consumatorii rămași. [Derularea și focusul Rentz](../../../release/rentz-native-score-history/README.md#rentz-native-history-scroll-focus) · [Contractul widgeturilor](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Sursa, costul și acceptanța nativă la consumatorii AAR | Clarifică cele trei diferențe la reconstrucția sursei pentru pachetul comun 0.3. Califică anteturile, bifele și notificările rămase, inclusiv debifarea manuală AutoGame în Rentz RO. Măsoară costul buildului din sursă și al celui împachetat pe aceleași intrări. [Auditul pachetului](../../../release/card-table-consumer-adoption/README.md) · [Antetul și AutoGame în Rentz](../../../release/rentz-native-table-acceptance/README.md#rentz-native-header-autogame) · [Împachetare și consum](../../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum) |

## Controlul comun „Automat”

- Verificați atingerea și spațiul controlului pe APK compact și cu text mărit în ambele limbi. [Contractul antetului](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)
- Verificați poziționarea antetului în fiecare consumator al AAR-ului. [Acceptanța nativă](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii)

[Matricea afișajului](../../testing/components/ATF_DisplayComponents.md) · [Calificarea pachetului Web](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
