# Recuperarea stocării și a profilului temporar pe Android

## Pe scurt

Instrumentația de stocare din proiect a rulat pe Android API 28, într-un profil temporar controlat. APK-ul semnat are intrări de rulare echivalente în ambele ediții Whist.

## Dovezi

- Toate cele 19 verificări au trecut în cele patru faze. Salvarea și clasamentul au fost recuperate prin stocarea Android după întreruperea scrierilor și repornirea procesului. Salvarea și-a păstrat identitatea și octeții.
- Proba a distins preferințele goale de JSON-ul invalid, tipul greșit al preferinței și XML-ul ilizibil. Salvările și datele de clasament deteriorate au fost păstrate, iar eroarea XML a apărut în română și engleză.
- Verificatorul a reconciliat toate cazurile pe faze. Curățarea a eliminat profilul și pachetele de test și a refăcut starea inițială a dispozitivului.

## Profilul temporar

Prima încercare a instalat APK-ul semnat și a deblocat profilul de test. După întreruperea pe gazdă, recuperarea a eliminat acel profil sub aceeași rezervare și a readus dispozitivul la starea inițială, cu profilul Owner fără pachete Whist. Recipisa de recuperare consemnează `NOT_RUN`.

Un profil nou a parcurs apoi cu succes toate cele patru faze și a fost eliminat. Cele două încercări au jurnale și verdicte separate.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul recuperării stocării](../../../docs/testing/ATF_Android.md#recuperarea-stocării)
