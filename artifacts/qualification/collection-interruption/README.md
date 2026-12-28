# Întreruperile colectării levatei pe Android

## Pe scurt

Detașarea mesei curente suspendă intervalul afișat al levatei încheiate și elimină apelurile în așteptare. Masa nouă reia intervalul la prima desenare.

## Dovezi

Cazurile controlate la cinci locuri detașează masa înaintea primei desenări și după 400 ms din intervalul vizibil de 1.500 ms. O detașare duplicată și o actualizare simultană a configurației duc la o singură înlocuire. Apelurile întârziate ale mesei vechi lasă sesiunea și masa nouă intacte.

- Colecția Gradle Display completă, rulată offline, a reconciliat 112 cazuri JUnit trecute cu un singur HTML de audit. Controlul a păstrat eliminarea ascultătorilor și a suprimat doar notificarea de refacere. Verificarea detașării a eșuat în acel caz.
- Pe emulatorul Android API 28 în portret, instrumentarea a îndepărtat masa reală înainte de prima desenare. Intervalul de 1.500 ms s-a păstrat cu animațiile sistemului activate și dezactivate. Colectarea a pornit doar pe masa nouă, iar ecranul scorului a eliberat ascultătorii.
- Suprapunerile sistemului și un cadru gol au limitat primele capturi de detașare la diagnostic. [Feedbackul Android](../../../docs/feedback/ATF_Platform.md#calificarea-modificărilor-vizuale) urmărește criteriile deschise. [Proba nativă în portret](#native-portrait-configuration) documentează schimbarea de configurație.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul componentelor de afișaj](../../../docs/testing/components/ATF_DisplayComponents.md)

<a id="native-table-replacement"></a>

## Înlocuirea mesei după detașare

APK-ul semnat Whist 0.35.2 a fost verificat la patru locuri, în portret standard, cu Android API 28. Proba a detașat masa activă cât timp cele patru cărți jucate erau vizibile.

```mermaid
flowchart LR
    OLD["Patru cărți jucate"] -->|detașează masa| WAIT["842 ms păstrate"]
    WAIT -->|prima desenare| NEW["Masa nouă"]
    NEW -->|încheie o singură dată| SCORE["Scorul final"]
```

<details>
<summary><strong>Legendă — dovezile înlocuirii</strong></summary>

- Masa veche a eliberat legătura de desenare și animația. Masa nouă a reluat același punct de salvare și același interval rămas.
- PNG-urile originale ale ferestrei înainte de detașare și după înlocuire sunt identice octet cu octet. Scorul a apărut o singură dată.

</details>

[Recipisa înlocuirii mesei](evidence/native-table-replacement.json)

<a id="native-overlapping-dialogs"></a>

## Dialoguri suprapuse în timpul colectării levatei

APK-ul semnat Whist 0.35.2 a fost verificat la patru locuri, în portret standard, cu Android API 28. Proba a deschis dialogul de scor curent și apoi istoricul scorului cât timp levata încheiată era vizibilă.

```mermaid
flowchart LR
    TABLE["Patru cărți vizibile"] -->|deschide scorul| LIVE["Scorul curent"]
    LIVE -->|deschide istoricul| STACK["Două dialoguri deschise"]
    STACK -->|închide istoricul| LIVE
    LIVE -->|închide scorul| RESUME["Aceleași patru cărți"]
    RESUME -->|expiră intervalul rămas| SCORE["Scorul final"]
```

<details>
<summary><strong>Legendă — dovezile dialogurilor și ale mesei</strong></summary>

- Intervalul vizibil rămas a stat suspendat mai mult decât cele 1.500 ms ale colectării. Închiderea istoricului a lăsat deschis dialogul de scor, iar intervalul a rămas suspendat.
- Închiderea scorului a reluat aceleași patru cărți cu timpul rămas exact. Punctul de salvare a corespuns valorilor de referință, iar scorul a apărut o singură dată.
- PNG-urile originale Android arată masa și dialogurile. XML-ul de accesibilitate asociază fiecare captură de dialog cu fereastra activă.

</details>

[Recipisa dialogurilor suprapuse](evidence/native-overlapping-dialogs.json)

<a id="native-collection-frame-pacing"></a>

## Ritmul cadrelor la colectarea nativă

Toate probele au folosit APK-ul semnat Whist 0.35.2 pe același emulator Android API 28 la 60 Hz, cu patru locuri, interfață în engleză, portret standard, font la 100% și animații activate. Fiecare reluare a folosit un utilizator temporar separat.

| Eșantion | Cadre de mișcare corelate | Randare (p50 / p95 / max) | Interval VSync maxim |
| --- | ---: | ---: | ---: |
| Eșantion inițial | 4/4 | 589,174 / 832,839 / 832,839 ms | 300,953 ms |
| Rulare 1 | 4/4 | 583,626 / 814,668 / 814,668 ms | 298,393 ms |
| Rulare 2 | 4/4 | 483,545 / 741,751 / 741,751 ms | 240,376 ms |
| Rulare 3 | 4/4 | 641,871 / 900,769 / 900,769 ms | 341,643 ms |

- Intervalele VSync au depășit două perioade nominale ale afișajului în 3/3 rulări. În 1/3 rulări, intervalul maxim a ajuns la cel puțin valoarea inițială de 300,953 ms.
- FrameMetrics a livrat toate notificările aferente cadrelor în mișcare. Capturile PNG și XML încadrează fiecare probă, iar aceeași levată s-a decontat o singură dată în fiecare rulare.
- [Metricile ferestrei Android](https://developer.android.com/reference/android/view/FrameMetrics) leagă mișcarea de VSync. Valorile descriu această probă pe emulator. [Proba configurației în portret](#native-portrait-configuration) documentează schimbarea de dimensiune.

[Recipisa inițială](evidence/native-collection-frame-pacing.json) · [Recipisa rulărilor repetate](evidence/native-collection-frame-pacing-repeat.json)

<a id="native-portrait-configuration"></a>

## Schimbarea configurației în portret

Pe APK-ul semnat Whist 0.35.2, la patru locuri și cu interfața în engleză, Android API 28 a schimbat efectiv înălțimea portretului de la 1080×1920 la 1080×1872 și a revenit la 1080×1920. Densitatea a rămas 440 dpi, iar fontul la 100%.

```mermaid
flowchart LR
    STANDARD["Patru cărți în portret"] -->|reducere reală a înălțimii| SHORT["Aceeași levată la 1080×1872"]
    SHORT -->|restaurare Android| RESTORE["Aceleași decupaje ale cărților"]
    RESTORE -->|închide scorul curent| SCORE["O singură actualizare a scorului"]
```

<details>
<summary><strong>Legendă — redimensionarea și colectarea</strong></summary>

- Callback-urile Android au confirmat înălțimea în dp 626 → 608 → 626. Dialogul de scor curent a păstrat aceeași levată și 1185 ms din intervalul ei vizibil.
- Capturile PixelCopy și XML verifică toate cele trei stări. După revenirea la dimensiunea standard a ecranului, cele patru decupaje și PNG-ul ferestrei au fost identice cu cele inițiale. Închiderea dialogului a decontat levata o singură dată.

</details>

[Recipisa configurației native în portret](evidence/native-collection-portrait-configuration.json)

<a id="native-home-resume"></a>

## Home și revenire în timpul colectării

APK-ul semnat Whist 0.35.1 Test a încheiat o levată legală la patru locuri, cu etichete în engleză, pe profilul standard în portret, cu Android API 28. Proba a deschis Home cât timp cele patru cărți erau vizibile și a revenit în aceeași partidă.

```mermaid
flowchart LR
    TABLE["Patru cărți pe masă"] -->|deschide Home| LAUNCHER["Whist în fundal"]
    LAUNCHER -->|revine în Whist| RESUME["Aceleași patru cărți jucate"]
    RESUME -->|afișează o singură dată| NEXT["Scorul final"]
```

<details>
<summary><strong>Legendă — stările capturate</strong></summary>

- PNG-urile ferestrei înainte de Home și după revenire sunt identice octet cu octet. Observațiile stării corespund celor patru cărți vizibile.
- Intervalul vizibil a rămas suspendat în fundal. După revenire, o singură tranziție a afișat scorurile așteptate pentru fixture.

</details>

[Recipisa nativă pentru Home și revenire](evidence/native-home-resume.json)
