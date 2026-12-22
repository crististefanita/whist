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
