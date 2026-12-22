# Interfața comună pentru jocuri de cărți

## Pe scurt

Registrul urmărește acceptanța nativă rămasă a interfeței Android comune și în ceilalți consumatori, inclusiv introducerea numelor Unicode. [Contractul bibliotecii](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorități și condiții de închidere

| ID | Ce rămâne | Criteriu de închidere |
|---|---|---|
| UIX01 · UIX02 | Configurațiile native suportate care mai rămân la scara normală | Compară ancorele, rotunjirile și lizibilitatea cărților pe AAR-ul fixat pentru fiecare joc. Folosește [profilul calificat la patru locuri pentru Hold’em și Rentz](../../../release/card-table-consumer-adoption/README.md#native-table-geometry) drept reper pentru dovezi și identitatea APK-ului. |
| UIX03 | Tastatură, selecție și focus în scenariile rămase la consumatori | Califică dialogurile, profilurile de limbă și limitele de nume rămase la consumatori. [Proba Whist pentru limita numelui](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) · [Tastatura și repornirea Rentz](../../../release/rentz-native-name-acceptance/README.md) |
| UIX04 | Ordinea locurilor și o mutare legală pe APK-ul instalat, în configurațiile rămase la consumatori | Verifică profilul nativ standard. Proiecția JVM și rularea Web Hold’em în copia de calificare la cinci și șase locuri au dovezi proprii. [Verificarea Hold’em](../../../release/card-table-consumer-adoption/README.md#holdem-five-six-seat-preflight) · [Mutare legală în Rentz nativ](../../../release/rentz-native-table-acceptance/README.md) |

## Controlul comun „Automat”

- Verificați atingerea și spațiul controlului pe APK compact și cu text mărit în ambele limbi. [Contractul antetului](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)

[Matricea afișajului](../../testing/components/ATF_DisplayComponents.md) · [Calificarea pachetului Web](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
