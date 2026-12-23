# Durata scrierii sincrone a checkpointului Android

## Pe scurt

Măsoară checkpointul de producție pe firul care deține sesiunea Android, cu stări legale de Whist. Proba măsoară separat codificarea și scrierea sincronă, în afara calculului de joc și a randării.

## Dovezi

APK-ul semnat a rulat pe un emulator Android API 28 în portret. Proba include 36 de salvări măsurate pe stare, 12 scrieri de încălzire și o primă scriere măsurată separat, de 144,01 ms.

| Stare | Pregătire p50 / p95 | Scriere sincronă p50 / p95 | Salvare completă p50 / p95 |
|---|---:|---:|---:|
| Licitația de deschidere | 1,37 / 75,62 ms | 27,48 / 113,69 ms | 31,23 / 154,57 ms |
| Mână de opt cărți în curs | 1,15 / 23,85 ms | 24,12 / 140,93 ms | 24,88 / 142,70 ms |
| Scor final | 1,43 / 13,76 ms | 24,11 / 109,82 ms | 28,38 / 110,80 ms |

- Cele 121 de salvări au produs fișiere XML cu octeți diferiți. Datele codificate au coincis cu fișierul, iar citirea din producție a refăcut starea originală.
- Controlul de succes a salvat checkpointul înaintea progresului, clasamentului și replay-ului. Un refuz injectat la commit a păstrat octeții anteriori și a oprit etapele ulterioare. O probă separată de I/O a verificat că funcția de raportare a primit excepția originală.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul stocării Android](../../../docs/testing/ATF_Android.md#recuperarea-stocării)
