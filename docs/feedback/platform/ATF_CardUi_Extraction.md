# Interfața comună pentru jocuri de cărți

## Pe scurt

Registrul urmărește acceptanța nativă rămasă a interfeței Android comune și în ceilalți consumatori, inclusiv introducerea numelor Unicode. [Contractul bibliotecii](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorități și condiții de închidere

| ID | Ce rămâne | Criteriu de închidere |
|---|---|---|
| UIX01 · UIX02 | Geometria și desenul la consumatori | Pe AAR-ul fixat pentru fiecare joc, compară ancorele, rotunjirile și lizibilitatea la același profil de ecran. Consemnează configurația, regiunea capturată și APK-ul. |
| UIX03 | Tastatură, selecție și focus în ceilalți consumatori | Whist a verificat dialogul nativ în RO/EN. A salvat zece litere din planul multilingv suplimentar, a respins-o pe a unsprezecea și a păstrat numele după repornire. Repetă proba în ceilalți consumatori. [Recipisă](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| UIX04 | Pozițiile și proiecțiile mesei | Consultă [dovezile Whist și verificările amânate](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii). Pentru fiecare consumator confruntă ordinea locală a locurilor și o mutare legală aplicată o singură dată. |
| UIX05 | Adoptarea widgeturilor comune de scor și istoric | Calificați derularea nativă, focusul, reluarea și păstrarea coloanelor specifice în fiecare consumator. Confirmați că etichetele, premiile și acțiunile rândurilor provin în continuare din adaptorul jocului. [Contractul widgeturilor](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Costul și acceptanța consumatorilor AAR | Consemnați coordonata AAR admisă și verdictul nativ pentru antet, chenare și notificări în fiecare consumator. Măsurați costul pe aceleași intrări pentru buildul din sursă și cel împachetat. [Împachetare și consum](../../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum) |

## Controlul comun „Automat”

- Verificați atingerea și spațiul controlului pe APK compact și cu text mărit în ambele limbi. Refacerea antetului păstrează valoarea furnizată de joc, iar o atingere produce o singură intenție. [Contractul antetului](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)
- Păstrați oprirea controlului activ disponibilă cât un răspuns AI este în așteptare. Un executant controlat livrează răspunsul după oprire; revizia și jurnalul comenzilor trebuie să rămână neschimbate.
- Confruntați bifarea la licitație, oprirea la scor, pauza și reluarea în Whist. Verificați separat poziționarea antetului în consumatorul care folosește AAR-ul. [Acceptanța nativă](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii)

[Matricea afișajului](../../testing/components/ATF_DisplayComponents.md) · [Calificarea pachetului Web](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
