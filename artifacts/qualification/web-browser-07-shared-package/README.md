# Calificarea pachetului comun Browser 0.7

## Pe scurt

Producătorul Whist a publicat o singură pereche de JAR-uri de rulare și de test. Lansatoarele existente Rentz și Hold’em au calificat aceiași octeți, cu versiunea candidat fixată în checkout-uri izolate.

```mermaid
flowchart LR
    SOURCE["Surse Whist"] -->|construiesc| PAIR["Pereche JAR<br/>Browser 0.7"]
    MANIFEST["Manifest producător"] -->|leagă| PAIR
    PAIR -->|rulează în| RENTZ["Adaptor Rentz"]
    PAIR -->|rulează în| HOLDEM["Adaptor Hold’em"]
    RENTZ -->|înregistrează| PROOF["Dovezi de acceptanță"]
    HOLDEM -->|înregistrează| PROOF
    APK["Ediții Android semnate"] -->|furnizează identitatea| PROOF
```

<details>
<summary><strong>Legendă — octeții publicați și probele consumatorilor</strong></summary>

- Manifestul leagă ambele JAR-uri și cele 108 intrări de commitul Whist revizuit. Ambii consumatori citesc același director al pachetului prin verificatorul obișnuit.
- Testele de flux extrase folosesc planul din JAR-ul de test. Proba de control a eșuat la încărcare când planul a fost omis.
- Edițiile Android semnate sunt artefacte independente ale fiecărui producător. Verificarea înainte și după confirmă aceiași octeți și același semnatar pentru fiecare ediție.

</details>

## Verificare

| Verificare | Rezultat |
| --- | --- |
| Export | Au trecut 17 teste din arhiva extrasă și 6 teste ale planului din surse. Verificatoarele au refuzat un commit producător diferit de cel declarat. |
| Rentz | Au trecut 51 de cazuri comune și 10.187 verificări ale adaptorului. O mână Levate pe profil normal s-a încheiat, iar aceleași patru totaluri au apărut în scor și istoric. Redeschiderea a păstrat starea salvată. |
| Hold’em | Au trecut 51 de cazuri comune, iar adaptorul a compilat. O mână pe profil normal a ajuns la compararea cărților cu cinci cărți comune, a conservat cele 8.000 de jetoane și a păstrat starea la redeschidere. |
| Identitate Android | Whist 0.34.0, Rentz 0.36.6 și Hold’em 0.20.0 au păstrat SHA-256 publicat, identitatea pachetului și semnatarul APK v2 înainte și după probe. APK-ul Hold’em a fost obținut prin acces autentificat la ediția oficială. |

<a id="holdem-five-six-seat-web"></a>

## Livrarea Web și adoptarea în Hold’em

| Versiune fixată în Hold’em | Observație pe desktopul standard |
| --- | --- |
| 0.5 publicată | `table.mjs` importă `seat-presentation.mjs`. Modulul se află în JAR-ul imuabil. Serverul omite ruta HTTP, răspunde cu 404, iar ecranul de configurare rămâne gol. |
| 0.7 în copia de calificare | Ruta modulului răspunde cu 200. Câte o mărire minimă la cinci și la șase locuri avansează o singură revizie și păstrează toate dreptunghiurile locurilor. |

Sursa publicată a Hold’em fixează în continuare versiunea 0.5. Adoptarea perechii 0.7 calificate aparține consumatorului.

- [Bonul de calificare desktop și JVM](../card-table-consumer-adoption/evidence/holdem-five-six-seat-preflight.json) · [Observațiile la cinci și la șase locuri](../card-table-consumer-adoption/README.md#holdem-five-six-seat-preflight) · [Proba API HTTP pentru versiunea 0.5 fixată](../web-holdem-pinned-adoption/README.md)

## Pachet și dovezi

- [JAR de rulare](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7.jar) · [SHA-256](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7.jar.sha256)
- [JAR comun de teste](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7-tests.jar) · [SHA-256](../../../atf-ui-browser/lib/atf-ui-browser-0.7/atf-ui-browser-0.7-tests.jar.sha256)
- [Manifestul producătorului](../../../atf-ui-browser/lib/atf-ui-browser-0.7/browser-build.json) · [Calificarea consumatorilor](evidence/qualification.json) · [Identitatea APK Android](evidence/apk-identity.json)
