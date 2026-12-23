# Importul unui istoric vechi pe Android

## Pe scurt

APK-ul Whist semnat reia o partidă salvată în formatul vechi de istoric. Calificarea verifică salvarea migrată și istoricul din aplicația instalată.

## Dovezi

- APK-ul semnat a reluat salvarea v2 originală pe Android API 28. Ambele deschideri au păstrat prima mână cu rezultate necunoscute și totalurile de pornire. Pentru mâna recuperată, toate cele patru locuri au păstrat licitațiile, levatele, punctele și totalurile așteptate.
- Valorile de accesibilitate ale dialogului au coincis cu cele ale vederii din aplicație. Rasterul Canvas al vederii native a arătat tăietura doar pentru contractul ratat. O salvare completă a servit drept control pentru rezultatele înregistrate și marcaje.
- Colecția Gradle History a trecut 71 de teste offline. Auditul a reconciliat toate cele 71 de rezultate JUnit cu un singur raport HTML canonic.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul istoricului](../../../docs/game/ATF_ScoreHistory.md)
