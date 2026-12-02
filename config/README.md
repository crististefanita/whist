# Configurarea proiectului

## Pe scurt

Acest director deține configurația și politicile generale ale proiectului. Politicile de livrare și semnare specifice modulului rămân în `release-tools`; rezultatele generate se păstrează în afara directoarelor sursă.

## Responsabilitatea configurației

| Intrare | Responsabilitate și efect |
|---|---|
| [atf.yaml](atf.yaml) | Setările bibliotecilor comune: limitele de afișare Reporting și căile de ieșire/Kit relative la proiect. |
| [Politica de guvernanță](atf-governance-policy.json) | Limba documentației, inventarul surselor și contractele de calitate revizuite. |
| [Responsabilitatea documentelor](documentation-ownership.json) | Ghidurile de intrare și documentul unic responsabil de fiecare mecanism extras. |
| [Colecțiile de teste](test-collections.json) | Responsabili executabili, limite de selecție și bugete de resurse. |
| [Revizia bilingvă](documentation-editions.json) | Inventarele documentelor EN/RO legate de commit. |
| [Politica de livrare](../release-tools/config/README.md) | Configurația RAG și de publicare deținută de modulul de livrare. |

## YAML canonic și descoperire

- Păstrează un singur fișier implicit la `config/atf.yaml`; `atf.yaml` și `atf.yml` din rădăcină, respectiv `config/atf.yml`, concurează la descoperire și sunt respinse de guvernanța proiectului.
- Core, Reporting, Console și Kit descoperă fișierul din rădăcina checkout-ului și din directoarele modulelor Maven declarate. Proprietățile explicite ale bibliotecilor sau căile din mediu își păstrează precedența documentată.
- Păstrează limitele Reporting de 240 de caractere pentru aserțiuni și 32768 pentru corpuri. `reporting.extent.outputDirectoryBase: project` și `testKit.baseDirectory: project` mențin semantica relativă la proiect după mutare.
- Lansatoarele copiază întregul director `config/`. Ele furnizează căi externe pentru build și dovezi; mutarea YAML-ului nu autorizează fișiere generate în acest director.
- [Componentele configurației](../atf-tests/src/test/java/atf/tests/governance/configuration/ConfigurationLocationComponentTest.java) verifică descoperirea din module, fișierele implicite duplicate/lipsă, suprascrierile explicite, ieșirea din căile permise și legarea lansatoarelor, fără Android.

[Harta proiectului](../README.md) · [Guvernanța documentației](../docs/governance/ATF_Documentation.md)
