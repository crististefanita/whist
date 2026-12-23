# Probabilitățile Hard la Whist cu două cărți

## Pe scurt

Calibrarea acoperă prima mână de două cărți în Whist românesc Standard la patru locuri. Ambele estimări evaluează dacă oferta făcută de Normal coincide cu numărul final de levate ale jucătorului.

```mermaid
flowchart LR
    D["256 de distribuții fixe de dezvoltare"] -->|reia jocul Normal din motor| N["Poziție publică și ofertă făcută"]
    N -->|estimează cu ponderile Hard| H["Estimare condiționată"]
    N -->|estimează cu ponderi unitare| U["Control cu ponderi neutre"]
    D -->|reia independent mutările| T["Levate câștigate pe loc"]
    H -->|furnizează probabilitatea| B["Eroare Brier pereche"]
    U -->|furnizează probabilitatea| B
    T -->|determină realizarea exactă a contractului| B
```

<details>
<summary><strong>Legendă — calibrare la două cărți</strong></summary>

- Controlul fixează ponderea licitațiilor la unu. Fiecare profil păstrează regula de oprire din motor, astfel că numărul de eșantioane poate diferi.
- Reluarea independentă a verificat 2.048 de mutări legale și 512 câștigători de levată. A respins și trei defecte injectate.
- Eroarea Brier folosește cele 768 de decizii cu oferte anterioare. Reeșantionarea păstrează împreună observațiile aceleiași distribuții.

</details>

| Ponderi Hard | Ponderi neutre | Diferență | Interval 95% pe distribuții |
| ---: | ---: | ---: | --- |
| 0,14099 | 0,14369 | −0,00270 | −0,00473 … −0,00068 |

Cele 256 de estimări fără oferte anterioare au coincis cu estimările de control. Jocurile înregistrate independent, celelalte mărimi de mână și politici adverse, precum și forța strategică pe distribuții independente rezervate rămân deschise.

- [Recipisa calibrării la două cărți](evidence/qualification.json)
- [Calibrarea la o carte](../hard-one-card-calibration/README.md)
- [Criteriile AI rămase](../../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare)
