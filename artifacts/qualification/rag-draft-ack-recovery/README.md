# RAG-21 · Recuperarea ciornei după pierderea confirmării

## Pe scurt

Transportul simulat acceptă ciorna, iar răspunsul se pierde. Un proces nou reia publicarea din jurnal, cu dosarele originale sigilate pentru 0.34.0, pregătit și blocat, în ambele ediții.

## Recuperarea ciornei originale

Procesul nou identifică ciorna după etichetă, destinație și marcajul candidatului înaintea încărcării fișierelor.

```mermaid
flowchart LR
    ACCEPTED["Ciornă acceptată"] -->|pierde răspunsul| PENDING["Creare în așteptare"]
    PENDING -->|reia în proces nou| LIST["Inventar autentificat"]
    LIST -->|găsește la pagina 2| DRAFT["ID-ul original"]
    DRAFT -->|încarcă și promovează| RESULT["Publicare verificată"]
```

<details>
<summary><strong>Legendă — confirmarea pierdută</strong></summary>

- Întreruperea lasă o singură ciornă nepromovată. Jurnalul încă are `createPending: true` și ID-ul publicării gol.
- Procesul nou înregistrează ID-ul ciornei găsite înainte de a porni încărcările rămase.
- Redeschiderea după finalizare verifică identitățile prin citiri.

</details>

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Dosar blocat | A fost refuzat înaintea oricărei cereri către transportul simulat. |
| Publicare întreruptă | O singură ciornă, fără fișiere încărcate. ID-ul local și încărcarea în așteptare sunt goale. |
| Reluare | Pagina a doua a inventarului autentificat a returnat ciorna potrivită. Sub ID-ul original s-au încărcat APK-ul și fișierul sumei de control și s-a făcut o singură promovare. |
| Redeschidere după finalizare | Opt citiri și zero scrieri. Octeții ambelor fișiere coincid cu intrările originale. |
| Dovezi originale | Cele 208 fișiere de dovadă și recipisele anterioare și-au păstrat hash-urile. |

- [Recipisa de calificare](evidence/qualification.json)
- [Recuperarea livrării și criteriile de adoptare](../../../docs/testing/execution/ATF_QualificationExecution.md#delivery-interruption-evidence)
