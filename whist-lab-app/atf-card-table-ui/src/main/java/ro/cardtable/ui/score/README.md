# Widgeturi pentru scor și istoric derulabil

## Pe scurt

Jocul proiectează valorile vizibile confirmate; biblioteca le afișează. Etichetele coloanelor, semnele scorurilor, ordinea jucătorilor, identitățile rândurilor și acțiunile detaliilor rămân intrări ale consumatorului. Widgeturile nu calculează puncte și nu decid câștigătorul.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    GAME["Stare confirmată a<br/>jocului"] -->|furnizează valori<br/>vizibile| ADAPTER["Adaptorul<br/>conținutului de joc"]
    ADAPTER -->|construiește rânduri| TABLE["ScoreTableContent"]
    ADAPTER -->|construiește istoricul| HISTORY["HistoryContent"]
    TABLE -->|furnizează rânduri<br/>către| ANDROID["ScoreTableView"]
    HISTORY -->|furnizează grupuri<br/>către| SCROLL["ScoreHistoryView"]
    TABLE -->|furnizează rânduri<br/>către| WEB["Proiecția<br/>browserului"]
    HISTORY -->|furnizează grupuri<br/>către| WEB
    SCROLL -->|deschide detalii după<br/>identitatea rândului<br/>prin| ADAPTER
```

<details>
<summary><strong>Legendă</strong></summary>

- Adaptorul jocului deține valorile confirmate și identitățile rândurilor; widgeturile Android și browserul consumă același conținut neutru.
- Callback-ul detaliilor întoarce identitatea rândului către adaptor.
- Widgeturile nu modifică jocul și nu calculează puncte.

</details>

## Contracte

| Contract | Responsabilitate |
|---|---|
| `ScoreTableContent` | Coloane imuabile cu ponderi și aliniere numerică, rânduri stabile, evidențiere și subliniere opționale. |
| `HistoryContent` | Grupuri imuabile de jucători, etichete furnizate de consumator, antete de rând fixate, legendă și descrieri accesibile. Identitățile duplicate și celulele nealiniate sunt refuzate înaintea afișării. Istoricul gol este valid. |
| `ScoreTableView` | Paleta și dimensiunile rândurilor din `ScoreGridStyle`; valorile, alinierea și evidențierea rândurilor vin din adaptor. |
| `ScoreHistoryView` | Etichete fixate, antete și valori sincronizate orizontal, rânduri aliniate vertical și afișare lizibilă în ferestre joase. Consumatorul poate furniza propriile identități accesibile prin accessorii panourilor. |
| `HistoryGridMetrics` | Măsurători în pixeli furnizate de platformă; minimele numerice rămân complete, spațiul suplimentar este distribuit, iar depășirea rămâne derulabilă. |
| `HistoryScrollSync` | Sincronizare bidirecțională fără bucle de reacție; eșecul unei ținte nu blochează derulările ulterioare. |

View-ul Android măsoară textul real. Fixture-urile JVM acoperă ferestre compacte și late, densități fracționare, fonturi mărite, ultimul jucător și ultimul rând. Ele califică măsurarea și politica evenimentelor; rasterul nativ, focusul accesibil și gesturile cer acceptanță separată pe platformă.

## Integrarea consumatorului

Creați conținutul dintr-un snapshot confirmat, furnizați un callback bazat pe identitatea stabilă a rândului și păstrați navigarea și persistența în afara widgetului. Adaptoarele browserului compilează aceleași clase portabile și le traduc în protocolul rendererului. Capacitatea coloanelor din browser trebuie verificată explicit înaintea adoptării altei familii de coloane.

[Frontiera modulului și împachetare](../../../../../../../README.md) · [Strategia de componente](../../../../../../../../../docs/testing/README.md)

<a id="rentz-native-history"></a>

### Acceptanța istoricului nativ Rentz

- APK-ul Rentz semnat verifică etichetele Δ și Σ, detaliile rândului și redeschiderea la același punct confirmat. [Dovezile istoricului nativ](../../../../../../../../../artifacts/qualification/rentz-native-score-history/README.md)
- La șase locuri, istoricul nativ aliniază anteturile cu scorurile la derularea orizontală și permite navigarea din tastatură între rânduri și celule. [Dovezile derulării și focusului](../../../../../../../../../artifacts/qualification/rentz-native-score-history/README.md#rentz-native-history-scroll-focus)
- La patru locuri, focusul de accesibilitate selectează al doilea rând confirmat, iar acțiunea rândului deschide detaliile corespunzătoare. [Focus de accesibilitate și redeschidere](../../../../../../../../../artifacts/qualification/rentz-native-score-history/README.md#rentz-native-history-accessibility-focus)
- La patru locuri, glisarea verticală ajunge la rândurile ascunse, iar revenirea din detalii păstrează rândurile vizibile și pozițiile lor. [Derulare verticală și revenire](../../../../../../../../../artifacts/qualification/rentz-native-score-history/README.md#rentz-native-history-vertical-restore)

### Istoricul nativ în Whist și Hold’em

- Whist deschide istoricul scorului și detaliile de punctaj prin acțiuni separate. Hold’em afișează acțiunile din mână în registrul de pariuri. [Trasee native și dovezi Whist](../../../../../../../../../artifacts/qualification/android-full-history-resume/README.md#whist-native-history-scroll-and-focus)

## Tipografia acțiunilor de rezultat

Acțiunile scorului au roluri comune dedicate: acțiunile principale folosesc 24 de unități logice, iar cele secundare 21, cu 50% peste rolurile vechi 16/14. Android consumă sp, iar Web rem; mărirea accesibilă se aplică o singură dată.

- Adaptorul nativ folosește `ScreenViews.scoreActionButton` sau `addScoreAction`. Etichetele împachetate folosesc înălțimea conținutului, cu țintă tactilă minimă de 48 de unități; controalele discrete cu înălțime fixă rămân separate.
- Adaptorul Web folosește aceleași tokenuri `ScoreTypography` exportate. Ferestrele înguste împachetează etichetele complete și derulează pagina scorului; scalarea desktop aparține contractului comun de viewport.
- Coloanele numerice, celulele istoricului, rangurile cărților, dialogurile generice și celelalte meniuri își păstrează rolurile. Adaptoarele jocurilor dețin textele localizate, valorile confirmate și callback-urile.
- Testele consumatorilor execută rendererul livrat și compară rolurile reale din AAR/JAR. Acoperiți RO/EN, ferestre scunde, text mărit, acțiuni accesibile, ordinea neschimbată a callback-urilor și respingerea stilurilor vechi sau scalate dublu.
