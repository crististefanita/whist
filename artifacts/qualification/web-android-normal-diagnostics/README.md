# Diagnostice APK și Chrome pe Android la profil normal

## Pe scurt

Dovezile arhivate provin din APK-ul semnat și Chrome 101 pe același Android API 28, în portret standard și cu scara implicită a textului. Reconcilierea acoperă același checkpoint al ultimei cărți în engleză și română. Încercarea curentă cu opt cărți s-a oprit la pregătirea utilizatorului de test.

## Dovezi

| Observație | Rezultat în ambele limbi |
| --- | --- |
| Ultima carte | Ambii clienți au admis același checkpoint și au jucat asul de treflă legal. |
| Colectare | Capturile păstrează cele patru fețe în mișcare. Raportul înregistrează limitele APK în dp și pe cele ale nodurilor Chrome în pixeli CSS. |
| Scor | Ambii clienți au încheiat aceeași levată, cu aceleași totaluri. |

Publicatorul PowerShell reparat a citit versiunea Reporting din POM și a generat raportul Extent cu toate cele 12 capturi originale inline. Perechea cu opt cărți și geometria meniurilor principal și de configurare rămân în registrul WEB-16.

- [Recipisa de calificare](evidence/qualification.json)
- [Procedura pentru APK și Chrome](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)

## Foaia de scor și istoricul pe același Android

Un singur Android API 28, portret 1080 × 1920 la 440 dpi, cu scara implicită a textului. APK-ul semnat Whist 0.35.2 și Chrome 101 pornesc din aceeași stare de joc validă la patru locuri, în EN și RO.

```mermaid
flowchart LR
    A["Mâna 24 · ultima carte legală"] --> B["APK Whist semnat"]
    A --> C["Chrome 101 · Whist Web"]
    B --> D["Foaie de scor → istoricul scorului"]
    C --> D
```

| Suprafață | Rezultat comun în EN și RO |
| --- | --- |
| Foaie de scor | Toate cele cinci coloane încap. Licitația, levatele, punctele mâinii și totalul fiecărui jucător coincid cu valorile de referință. |
| Istoricul scorului | Ambele istorice au 24 de mâini. APK-ul afișează ultimul rând. În DOM-ul Chrome coincid licitațiile și totalurile. |

În Chrome, ultimul rând era la 591–619 px CSS, iar Închide la 684–724 px CSS, într-un viewport de 571 px CSS. Niciun container părinte nu oferea derulare verticală. Escape a revenit la foaia de scor în ambele limbi și a păstrat starea finală de joc.

După corecția de înălțime, derularea tactilă a ajuns la mâna 24, iar Închide a revenit la același scor în EN și RO. Chrome 101 a folosit înălțimea măsurată pentru a păstra istoricul în zona vizibilă. [Retestare tactilă](evidence/score-history-chrome101-fix.json)

Capturile PNG și XML sunt încadrate de observații identice ale stării jocului sau ale randării. Chrome a folosit JVM-ul local și JAR-ul comun prin ruta ADB. Recipisa fixează identitatea intrărilor și a buildurilor, plus amprentele capturilor. [Recipisa pentru scor și istoric](evidence/score-history.json)
