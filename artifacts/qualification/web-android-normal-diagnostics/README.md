# Diagnostice APK și Chrome pe Android la profil normal

## Pe scurt

Dovezile arhivate provin din APK-ul semnat și Chrome 101 pe același Android API 28, în portret standard și cu scara implicită a textului. Reconcilierea acoperă același checkpoint al ultimei cărți în engleză și română. [Retestarea cu opt cărți](../web-eight-card-android/README.md#eight-card-0352-retest) documentează perechea dintre APK-ul semnat și Chrome.

## Dovezi

| Observație | Rezultat în ambele limbi |
| --- | --- |
| Ultima carte | Ambii clienți au admis același checkpoint și au jucat asul de treflă legal. |
| Colectare | Capturile păstrează cele patru fețe în mișcare. Raportul înregistrează limitele APK în dp și pe cele ale nodurilor Chrome în pixeli CSS. |
| Scor | Ambii clienți au încheiat aceeași levată, cu aceleași totaluri. |

Publicatorul PowerShell reparat a citit versiunea Reporting din POM și a generat raportul Extent cu toate cele 12 capturi originale inline. Geometria meniurilor principal și de configurare pentru versiunile curente rămâne în registrul WEB-16.

- [Recipisa de calificare](evidence/qualification.json)
- [Procedura pentru APK și Chrome](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)

## Foaia de scor și istoricul pe același Android

Un singur Android API 28, portret 1080 × 1920 la 440 dpi, cu scara implicită a textului. APK-ul semnat Whist 0.35.2 și Chrome 101 pornesc din aceeași stare de joc validă la patru locuri, în EN și RO.

```mermaid
flowchart LR
    A["Mâna 24 · ultima carte legală"] -->|alimentează| B["APK Whist semnat"]
    A -->|alimentează| C["Chrome 101 · Whist Web"]
    B -->|afișează| D["Foaia de scor și istoricul"]
    C -->|afișează| D
```

<details>
<summary><strong>Legendă pentru intrări și verificări</strong></summary>

- Starea de referință fixează ultima carte legală și datele de punctaj în ambii clienți.
- APK-ul și Chrome își randează propriile interfețe. Capturile PNG și XML păstrează același scor și istoric în fiecare client.
- Chrome folosește JVM-ul local și JAR-ul comun prin ADB.

</details>

| Suprafață | Rezultat comun în EN și RO |
| --- | --- |
| Foaie de scor | Toate cele cinci coloane încap. Licitația, levatele, punctele mâinii și totalul fiecărui jucător coincid cu valorile de referință. |
| Istoricul scorului | Ambele istorice au 24 de mâini. APK-ul afișează ultimul rând. În DOM-ul Chrome coincid licitațiile și totalurile. |
| Chrome 101 înainte de corecție | Ultimul rând era la 591–619 px CSS, iar Închide la 684–724 px CSS, într-o zonă vizibilă de 571 px CSS. Nu exista derulare verticală. Escape păstra scorul. [Recipisa de referință](evidence/score-history.json) |
| Chrome 101 după corecție | Înălțimea măsurată păstrează istoricul în zona vizibilă. Derularea tactilă ajunge la mâna 24, iar Închide revine la același scor. [Retestare tactilă](evidence/score-history-chrome101-fix.json) |
