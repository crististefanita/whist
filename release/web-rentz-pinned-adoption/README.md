# Calificarea pachetului Web 0.6 fixat în Rentz

## Pe scurt

Lansatorul normal de componente Rentz a rulat la commitul `8d6f8b0b981747c9de4843669fc5f671b0025224`, cu JAR-urile de rulare și de test fixate la versiunea 0.6. Gradle a generat catalogul de realizări din regulile Rentz.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Identitatea artefactelor | Cele două JAR-uri și sumele lor de control au coincis cu manifestul fixat și cu exemplarele din checkoutul Rentz. Verificatorul a respins un alt commit sursă. |
| Contractul comun de viewport | JAR-ul de test exportat conține contractul. Toate cele 51 de cazuri au trecut cu JAR-ul de rulare fixat. |
| Adaptorul Rentz | Lansatorul normal a trecut 10.187 verificări, inclusiv proiecția nativă a scorului și istoricului, comenzile legale, ordinea turelor și restaurarea checkpointului. |

- Arhiva reconciliază 102 din 103 intrări. Două resurse Web au același text ca în Git după normalizarea finalurilor de linie.
- JAR-ul sursă Android al aceluiași producător conține exact octeții `HistoryContent.java` din manifest. Proveniența fișierului brut `Start-CardTableBrowser.ps1` rămâne deschisă.

- [Recipisa de calificare](evidence/qualification.json)
- [Biblioteca Web pentru adaptoare](../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
