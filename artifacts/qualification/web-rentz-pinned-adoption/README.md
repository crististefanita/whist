# Calificarea pachetului Web 0.6 fixat în Rentz

## Pe scurt

Lansatorul normal de componente Rentz a rulat la commitul `8d6f8b0b981747c9de4843669fc5f671b0025224`, cu JAR-urile de rulare și de test fixate la versiunea 0.6. Gradle a generat catalogul de realizări din regulile Rentz.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Identitatea artefactelor | Cele două JAR-uri și sumele lor de control au coincis cu manifestul fixat și cu exemplarele din checkoutul Rentz. Verificatorul a respins un alt commit sursă. |
| Contractul comun de viewport | JAR-ul de test exportat conține contractul. Toate cele 51 de cazuri au trecut cu JAR-ul de rulare fixat. |
| Adaptorul Rentz | Lansatorul normal a trecut 10.187 verificări, inclusiv proiecția nativă a scorului și istoricului, comenzile legale, ordinea turelor și restaurarea checkpointului. |

- Auditul de la adoptare reconciliase 102 din cele 103 intrări din manifest. Două resurse Web au același text ca în Git după normalizarea finalurilor de linie.
- JAR-ul sursă Android al aceluiași producător conține exact octeții `HistoryContent.java` din manifest.
- Fișierul fizic `Start-CardTableBrowser.ps1` recuperat din checkoutul live Whist are suma SHA-256 consemnată în manifest. Are 44 de finaluri CRLF și 35 LF. Blobul Git al producătorului are 79 de finaluri LF și același text după normalizare. Inventarul este acum reconciliat pentru toate cele 103 intrări.

- [Recipisa de calificare la adoptare](evidence/qualification.json)
- [Recipisa de proveniență a lansatorului](evidence/launcher-provenance.json)
- [Biblioteca Web pentru adaptoare](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
