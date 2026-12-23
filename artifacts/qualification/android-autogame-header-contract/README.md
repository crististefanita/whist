# Contractul antetului AutoGame pe Android

## Pe scurt

Calificarea folosește componenta comună `GameTitleBar` din APK-ul de depanare semnat pe Android API 28. Proba observă controlul AutoGame montat în română și engleză, pe profilul portret standard.

## Dovezi

| Control montat | Rezultat observat în română și engleză |
| --- | --- |
| Montare și înlocuire cu starea furnizată de joc, bifată sau nebifată | Starea vizibilă a coincis cu valoarea furnizată. Montarea și înlocuirea au emis zero apeluri. |
| O atingere pe controlul activ | Controlul a emis un singur apel cu valoarea inversă. Antetul reconstruit a afișat noua stare acceptată, cu zero apeluri suplimentare. |
| Atingere pe controlul dezactivat și bifat | Controlul a rămas bifat, cu zero apeluri. |
| Antet fără acțiunea AutoGame | Controlul a lipsit. |

Runnerul a transmis evenimentele finale de atingere controlului Android montat. Calificarea acoperă contractul controlului comun la scara standard a textului.

- Colecția Gradle Display a trecut offline toate cele 112 cazuri. Cele opt cazuri `AutoGameHeaderComponentTest` au avut zero eșecuri, erori sau omisiuni.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul antetului mesei](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)
