# Card Table 0.3 în Hold’em

## Pe scurt

Arborele de surse publicat pentru Hold’em fixează coordonata `ro.cardtable:card-table-ui:0.3` în aplicația Android. AAR-ul și recipisa de producție au aceiași octeți ca în dosarul versiunii semnate Rentz.

```mermaid
flowchart LR
    P["Sursa Whist declarată"] -->|identifică intrările pentru comparație| R["Manifestul versiunii 0.3"]
    R -->|verifică octeții publicați| H["Consumatorul Android Hold’em"]
    R -->|identifică același pachet| T["Consumatorul Android Rentz"]
```

<details>
<summary><strong>Legendă — producător și consumatori</strong></summary>

- Commitul Whist declarat confirmă 78 din 81 de intrări de producție cu conversiile de terminatori de linie verificate. Celelalte trei fișiere au amprentele așteptate în JAR-urile de surse publicate, iar textul normalizat la LF coincide cu cel din commit. Reconstrucția exactă din revizia declarată rămâne deschisă.
- Hold’em rezolvă coordonata din depozitul Maven versionat. Auditul verifică declarația Gradle și fișierele la un commit public fixat.
- Recipisa Rentz identifică același AAR. Comenzile native și comparația costului de build au criterii de acceptanță proprii.

</details>

Toate cele 13 fișiere din cele trei coordonate fixate coincid cu Rentz. AAR-ul de 95.564 de octeți are amprenta SHA-256 așteptată, iar verificatorul a respins modificarea unui octet.

- [Recipisa pachetului](evidence/holdem-card-table-0.3.json)
- [Contractul bibliotecii comune](../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum)
- [Criteriile UIX06 rămase](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)
