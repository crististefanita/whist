# Vârfuri de memorie Extent în rapoartele Gradle

## Pe scurt

Biblioteca Extent folosită de proiect a fost măsurată în două profiluri de teste Gradle offline. Fiecare pereche a folosit aceleași teste și a comparat scrierea după fiecare clasă cu publicarea la închidere prin opțiunea existentă a adaptorului `atf.gradle.audit.finalReportOnly`.

## Profiluri măsurate

Săgețile indică publicarea periodică urmată de publicarea doar la final. Ambele variante au păstrat randarea finală la închiderea raportului.

| Profil Gradle | Teste pe variantă | Apeluri intermediare `flush()` | Vârf JVM la randare (MiB) | Vârf al setului de lucru Chromium la navigare (MiB) |
|---|---:|---:|---:|---:|
| `:ai-lab:test` | 11 | 1 → 0 | 43,3 → 43,1 | 310,6 → 419,9 |
| `:game-core:test` | 51 | 6 → 0 | 197,5 → 180,6 | 870,3 → 866,7 |

- Inspecția independentă a confirmat aceleași identități JUnit și verdicte. Valorile de audit ale motorului au coincis exact. În AI am verificat identitatea încărcătorului de clase în fiecare proces și egalitatea mulțimii declarate, păstrând rapoartele brute.
- Vârfurile la randare și la navigare provin din eșantionarea proceselor, într-o singură pereche per profil. În fișierul intermediar a fost observat HTML complet, iar recipisa separă numărul exact de apeluri publice de evenimentele de fișier măsurate.
- Procese Chromium noi au deschis offline aceleași observații în ambele variante. În motor, vârful la închidere a crescut de la 150,6 la 180,6 MiB, deși vârful de randare măsurat a scăzut.
- Măsurătorile acoperă cele două loturi de componente declarate. Proba separată cu PNG-uri incluse își păstrează intrările și măsurătorile proprii.

## Pornirea Gradle

- Rulările pe Windows au reutilizat Gradle 9.6.1 și cache-ul existent de dependențe în mod offline. Proba de citire a deschis toate cele 341 de fișiere JAR ale distribuției.
- O singură conexiune prin API-ul public Gradle a rulat secvențial ambele variante în distribuția instalată. Fiecare variantă a folosit procese de test și directoare de raport noi.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul de măsurare a rapoartelor](../../../docs/testing/reporting/ATF_Presentation.md#consumer-resource-envelope)
- [Calificarea separată cu PNG inclus](../report-isolated-peaks/README.md)
