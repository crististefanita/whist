# Calificarea Web Hold’em cu perechea fixată la 0.5

## Pe scurt

Adaptorul Web Hold’em a folosit JAR-urile imuabile de rulare și de teste comune fixate la 0.5. Manifestul producătorului și sumele de control identifică perechea verificată de lansatorul obișnuit Hold’em.

```mermaid
flowchart LR
    P["Manifestul producătorului Whist"] -->|leagă amprentele| J["Rulare și teste comune 0.5"]
    J -->|furnizează intrările fixate| H["Lansatorul de componente Holdem"]
    H -->|rulează| T["Cazuri de componente comune"]
    H -->|construiește| A["Adaptorul Web Holdem"]
    A -->|rulează| G["Sesiune locală de joc"]
```

<details>
<summary><strong>Legendă — octeții producătorului și comportamentul consumatorului</strong></summary>

- Manifestul restaurat coincide cu originalul producătorului și copia consumatorului. Toate cele 73 de intrări sunt reconciliate, inclusiv octeții exacți ai fișierului HistoryContent din JAR-ul publicat de surse Android core.
- Un checkout Windows nou păstrează fișierele sumelor de control. Verificatorul a respins manifestul modificat, suma de control convertită și declarația de versiune greșită.
- Rentz păstrează perechea 0.6 calificată separat.

</details>

| Verificare | Rezultat |
| --- | --- |
| Contract comun | Au trecut 51 din 51 de cazuri prin lansatorul obișnuit de componente Hold’em. |
| Adaptor real | Două mâini Normal la patru locuri s-au încheiat prin API-ul HTTP local. Rularea a verificat ordinea acțiunilor legale, o singură revizie pentru fiecare acțiune acceptată, conservarea jetoanelor și starea la redeschidere. |
| Identitate Android | Cele 13 fișiere fixate ale pachetului și manifestele asociate au coincis înainte și după rularea Web. Identitatea APK-ului vine din metadatele publicate. Adresa anonimă a răspuns cu HTTP 404. |

Rularea standard în Edge a constatat o problemă distinctă de livrare a modulului din versiunea 0.5. [Livrarea curentă și calificarea versiunii 0.7](../web-browser-07-shared-package/README.md#holdem-five-six-seat-web)

- [Recipisa calificării Web Hold’em](evidence/qualification.json)
- [Perechea publicată și versiunile fixate](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare)
- [Calificarea pachetului comun Browser 0.7](../web-browser-07-shared-package/README.md)
