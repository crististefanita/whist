# Colectarea levatei după detașarea mesei Android

## Pe scurt

Detașarea mesei curente suspendă intervalul afișat al levatei încheiate și elimină apelurile în așteptare. Masa nouă reia intervalul la prima desenare.

## Dovezi

Cazurile controlate la cinci locuri detașează masa înaintea primei desenări și după 400 ms din intervalul vizibil de 1.500 ms. O detașare duplicată și o actualizare simultană a configurației duc la o singură înlocuire. Apelurile întârziate ale mesei vechi lasă sesiunea și masa nouă intacte.

- Colecția Gradle Display completă, rulată offline, a reconciliat 112 cazuri JUnit trecute cu un singur HTML de audit. Controlul a păstrat eliminarea ascultătorilor și a suprimat doar notificarea de refacere. Verificarea detașării a eșuat în acel caz.
- Pe emulatorul Android API 28 în portret, instrumentarea a îndepărtat masa reală înainte de prima desenare. Intervalul de 1.500 ms s-a păstrat cu animațiile sistemului activate și dezactivate. Colectarea a pornit doar pe masa nouă, iar ecranul scorului a eliberat ascultătorii.
- Suprapunerile sistemului și o imagine goală limitează PNG-urile păstrate la diagnostic. Acceptanța pixelilor și a ritmului cadrelor rămâne în [feedbackul Android](../../docs/feedback/platform/ATF_Android.md#calificarea-modificărilor-vizuale).

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul componentelor de afișaj](../../docs/testing/components/ATF_DisplayComponents.md)
