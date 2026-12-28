# Whist Web și APK pe Android standard

## Pe scurt

Whist Lab a fost verificat în engleză și română pe același emulator Android API 28, la 1080 × 1920, 440 dpi și cu textul implicit. Checkpointul de Whist românesc la patru locuri ajunge la mâna 11 cu opt cărți la locul uman.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Meniul principal și configurarea în APK | Comenzile localizate și selectoarele de jucători, joc și AI au avut limite vizibile. Meniul principal și configurarea nu au avut interval de derulare verticală la acest profil. |
| Licitare și joc în APK | Ambele faze au afișat cele opt cărți din checkpoint. Locul 0 a licitat 0 și a jucat 7♠. Cartea a fost depusă o singură dată și au rămas șapte cărți în mână. |
| APK–Chrome | Ambele randări au restaurat aceiași octeți ai checkpointului pentru fiecare fază. Raportul consemnează viewport-ul, limitele widgeturilor, intervalele de derulare și capturile originale inline. |
| Acțiuni manuale | Licitația de 0 și depunerea unică a cărții 7♠ au fost observate în ambele randări și limbi. |

Viewport-ul util a măsurat 392,73 × 626,18 dp în APK și 393,09 × 571,27 px CSS în Chrome. Ambele randări au păstrat mâna de opt cărți ancorată jos. Meniul principal și configurarea nu au avut depășiri ale zonei de derulare în niciuna dintre randări.

- [Recipisa de calificare](evidence/qualification.json)
- [Prezentarea Browser](../../../docs/platform/ATF_BrowserPresentation.md)

<a id="eight-card-0352-retest"></a>

## Retestare cu Whist 0.35.2

APK-ul semnat și Chrome 101 au deschis aceeași stare de joc la patru locuri pe un singur Android la profil normal. Cele opt cărți au fost vizibile la licitare și la joc în EN și RO.

| Pas | Rezultat în ambii clienți |
| --- | --- |
| Deschiderea mâinii 11 | Clienții au restaurat aceleași opt cărți și același istoric al scorului. |
| Confirmarea licitației 0 | Locul 0 a înregistrat licitația și a păstrat cele opt cărți. |
| Jocul cărții 7♣ | Cartea a fost depusă o singură dată. Următorul tur al jucătorului a afișat șapte cărți și aceeași stare de joc. |

- [Recipisa retestării](evidence/eight-card-0352.json) identifică APK-ul, browserul, JAR-ul și capturile originale PNG și XML. Auditul păstrează în Extent toate cele 12 capturi originale inline.
