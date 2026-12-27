# Întreruperile colectării levatei pe Android

## Pe scurt

Detașarea mesei curente suspendă intervalul afișat al levatei încheiate și elimină apelurile în așteptare. Masa nouă reia intervalul la prima desenare.

## Dovezi

Cazurile controlate la cinci locuri detașează masa înaintea primei desenări și după 400 ms din intervalul vizibil de 1.500 ms. O detașare duplicată și o actualizare simultană a configurației duc la o singură înlocuire. Apelurile întârziate ale mesei vechi lasă sesiunea și masa nouă intacte.

- Colecția Gradle Display completă, rulată offline, a reconciliat 112 cazuri JUnit trecute cu un singur HTML de audit. Controlul a păstrat eliminarea ascultătorilor și a suprimat doar notificarea de refacere. Verificarea detașării a eșuat în acel caz.
- Pe emulatorul Android API 28 în portret, instrumentarea a îndepărtat masa reală înainte de prima desenare. Intervalul de 1.500 ms s-a păstrat cu animațiile sistemului activate și dezactivate. Colectarea a pornit doar pe masa nouă, iar ecranul scorului a eliberat ascultătorii.
- Suprapunerile sistemului și o imagine goală limitează PNG-urile de la detașare la diagnostic. [Feedbackul Android](../../../docs/feedback/ATF_Android.md#calificarea-modificărilor-vizuale) urmărește verificările rămase pentru raster și ritmul cadrelor.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul componentelor de afișaj](../../../docs/testing/components/ATF_DisplayComponents.md)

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
