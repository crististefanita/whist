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
- [Criteriile UIX06 rămase](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)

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
