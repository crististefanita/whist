# Probabilitățile Hard la Whist cu trei cărți

## Calibrare pe distribuții de dezvoltare

Prima mână de trei cărți din Whist românesc Standard la patru locuri a fost evaluată pe 256 de distribuții fixe de dezvoltare. Estimarea Hard și controlul cu ponderi neutre au evaluat realizarea exactă a contractului licitat de Normal.

| Populație | Brier Hard | Brier neutru | Diferență | Interval 95% pe distribuții |
| --- | ---: | ---: | ---: | --- |
| 768 de decizii cu oferte anterioare | 0,18101 | 0,18161 | −0,00060 | −0,00291 … +0,00175 |

- Intervalul pe perechi include zero. Cele 256 de decizii fără oferte anterioare au coincis cu estimările de control.
- Reluarea independentă a verificat 3.072 de mutări legale și 768 de câștigători de levată și a respins trei defecte injectate.
- Jocurile înregistrate, celelalte mărimi de mână și politici adverse, precum și forța strategică pe distribuții independente rezervate rămân deschise.

- [Recipisa calibrării la trei cărți](evidence/qualification.json)
- [Metoda la două cărți și controlul cu ponderi neutre](../hard-two-card-calibration/README.md)
- [Criteriile AI rămase](../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare)
