# Card Table 0.3 în Hold’em

## Pe scurt

Arborele de surse publicat pentru Hold’em fixează coordonata `ro.cardtable:card-table-ui:0.3` în aplicația Android. AAR-ul și recipisa de producție au aceiași octeți ca în dosarul versiunii semnate Rentz.

```mermaid
flowchart LR
    P["Commitul Whist fixat"] -->|furnizează sursele| M["Reconstrucție exactă"]
    J["JAR-urile de surse publicate"] -->|confirmă terminatorii de linie| M
    M -->|reproduce 81 de amprente| R["Manifestul versiunii 0.3"]
    R -->|confirmă recipisa publicată| H["Consumatorul Android Hold’em"]
    R -->|confirmă recipisa publicată| T["Consumatorul Android Rentz"]
```

<details>
<summary><strong>Legendă — materializarea sursei și consumatorii</strong></summary>

- Amprenta exactă a exportului acoperă 81 de intrări de producție din Whist 5d41b45b. JAR-urile de surse publicate confirmă câte un LF între terminatori CRLF în fiecare dintre cele trei fișiere divergente.
- Verificatorul aplică acei terminatori obiectelor Git imuabile și compară octeții cu ambele recipise. Respinge toate cele 16 controale negative.
- Pachetul, comenzile native și comparația costului de build au dovezi proprii.

</details>

Toate cele 13 fișiere din cele trei coordonate fixate coincid cu Rentz. AAR-ul de 95.564 de octeți are amprenta SHA-256 așteptată, iar verificatorul a respins modificarea unui octet.

- [Reconstrucția exactă a sursei](evidence/card-table-0.3-source-materialization.json)
- [Recipisa pachetului](evidence/holdem-card-table-0.3.json)
- [Contractul bibliotecii comune](../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum)
- [Controalele Android native Hold’em](#holdem-native-standard-profile)

<a id="source-versus-aar-build-cost"></a>

## Costul buildului din sursă și cu AAR

Același consumator Android Hold’em și aceleași 81 de intrări verificate au stat la baza ambelor fluxuri de build. Fiecare rulare măsurată a asamblat aceeași variantă de aplicație cu instrumentele din cache.

```mermaid
flowchart LR
    C["Același consumator și aceleași intrări"] -->|include proiectele release| S["Build din sursă"]
    C -->|rezolvă artefactele release fixate| A["Build cu AAR"]
    S -->|asamblează| O["Aceeași variantă APK"]
    A -->|asamblează| O
```

<details>
<summary><strong>Legendă — fluxuri de build comparabile</strong></summary>

- Fluxul din sursă construiește biblioteca din intrările producătorului reconstruite. Cel cu AAR folosește pachetul Card Table Android și dependența core fixate. Dependența pentru politica de nume rămâne fixată.
- Intervalele acoperă comanda Gradle integrală, în mod offline. Fiecare flux folosește dependențele și procesul Gradle deja încălzite. Cache-urile de build și de configurare sunt dezactivate în ambele fluxuri.
- Fiecare pereche include un build curat, o reluare fără schimbări și aceeași editare doar în aplicație. Recipisa păstrează rezoluția ambelor classpath-uri și comparația APK-urilor.

</details>

| Pereche de builduri curate și ordine | Sursă | AAR | Sursă − AAR |
| --- | ---: | ---: | ---: |
| 1 · AAR → Sursă | 21,20 s | 31,20 s | −9,99 s |
| 2 · Sursă → AAR | 18,34 s | 12,45 s | +5,88 s |

| Fază | Mediană sursă | Mediană AAR | Sursă − AAR |
| --- | ---: | ---: | ---: |
| Build curat | 19,77 s | 21,82 s | −2,05 s |
| Reluare fără schimbări | 4,46 s | 4,25 s | +0,21 s |
| Editare doar în aplicație | 4,63 s | 4,13 s | +0,50 s |

Fluxul mai rapid la buildul curat s-a schimbat între perechi. APK-urile admise au aceiași octeți în manifest și resurse și același semnatar. Partiționarea DEX și clasele auxiliare generate diferă.

- [Recipisa costurilor și a rezoluției](evidence/card-table-0.3-source-vs-aar-cost.json)

<a id="holdem-native-standard-profile"></a>

## Hold’em pe profilul Android standard

Două builduri Hold’em 0.20.0 au rulat un turneu Normal la patru locuri pe Android API 28, la scara standard a ecranului. APK-ul publicat folosește Card Table UI 0.1.10. APK-ul debug păstrat folosește AAR-ul Card Table UI 0.3 fixat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    SETUP["Setare masă"] -->|deschide| TABLE["Antetul mesei"]
    TABLE -->|comută| AUTO["Joc automat"]
    TABLE -->|încheie| SCORE["Scorul mâinii"]
    SCORE -->|arată| NOTICE["Realizări"]
    NOTICE -->|revine la| SCORE
```

<details>
<summary><strong>Legendă — controalele native și progresul în aplicație</strong></summary>

- Bifa din configurare a comutat afișarea șansei de câștig. În mâna 1, bifa comună de joc automat a fost activată și dezactivată prin atingere și și-a păstrat zona de 235 × 132 px.
- Primul showdown a acordat realizarea în aplicație. Închiderea dialogului a păstrat același scor final al mâinii, iar mâna 2 a pornit cu jocul automat debifat și cu șansa de câștig afișată.
- Capturile PNG native sunt încadrate de instantanee XML de accesibilitate. Două capturi de configurare ale APK-ului publicat includ un banner tranzitoriu al lansatorului deasupra bifei măsurate. Fiecare rulare a restaurat inventarul original al profilului Owner.

</details>

| Build | Verificări pe profilul standard |
| --- | --- |
| APK publicat · Card Table UI 0.1.10 | Sunt confirmate poziția antetului, bifa din configurare, comutarea în aceeași mână și dialogul realizării câștigate. |
| APK debug păstrat · Card Table UI 0.3 | Același traseu a trecut pe APK-ul identificat separat din buildul cu pachetul AAR. |

[Dovezi Android pe profilul standard](evidence/holdem-native-standard-profile.json)

[Dovezi native pentru Card Table UI 0.3](evidence/holdem-aar03-standard-profile.json)

[Dialogul de realizări Rentz](../rentz-native-table-acceptance/README.md#rentz-native-achievement-notice)
