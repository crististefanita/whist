<a id="governance-kit"></a>
# Governance Kit — reguli comune, politici locale

## Pe scurt

Governance Kit oferă o singură implementare pentru verificările portabile de documentație și surse. Proiectul consumator păstrează inventarul, profilul explicit și testele JUnit care decid acceptanța.

| Responsabilitate | Proprietar | Limită |
|---|---|---|
| Algoritmi, diagnostice și regresii negative | Biblioteca | Fără reguli ale aplicației |
| Module, excepții și cerințe suplimentare | Consumatorul | Fără copii ale algoritmilor |
| Selecție JUnit și dovezi de execuție | Wrapper-ul local | Fără descoperire implicită din JAR |

## Integrare

- Coordonată: `atf.api:atf-governance-kit:1.0.0-g20`; Java 21, fără dependență runtime de JUnit.
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexicală existentă. Ea este distinctă de orice modul Core definit de consumator.
- Declarați biblioteca în scope `test`. Scope `compile` este justificat doar pentru adaptoare din `src/main` ale unui modul de suport pentru teste; nu o distribuiți cu aplicația.
- Păstrați perechea JAR/POM în `lib/`. Faza Maven `validate` instalează POM-ul real, cu dependențele sale; nu generați un POM gol.

## Contract verificabil

Whist transmite diagrama și legenda originale către Governance Kit. Titlul poate fi simplu sau încadrat într-un singur `<strong>`. [Dovada adoptării locale](../artifacts/governance-legend-adoption/README.md)

Un root greșit, un inventar obligatoriu gol sau un ID obligatoriu neexecutat trebuie să oprească verificarea. O constatare păstrează codul regulii, calea, linia, observația, cerința și remedierea.

- Testele locale invocă regulile comune și își păstrează fixture-urile negative.
- O regulă specifică se adaugă explicit; nu înlocuiește lista obligatorie de reguli comune.

## Mentenanță

Consultați [contractul de distribuire și acceptanță](../docs/governance/ATF_Governance_Library.md) pentru responsabilități, verificarea binarului încărcat și limitele dovezilor. Modificările algoritmilor și regresiile lor se întrețin la producător; politicile de produs rămân locale.

## Limita curentă a analizei surselor

| Proprietar | Responsabilitate pentru analiza surselor |
|---|---|
| Core | Unicode, comentarii și literali |
| Governance Kit | Loturi admise de surse, fapte sintactice, reguli reutilizabile și diagnostice |
| Whist | Praguri, identități ale adnotărilor și protocolul dovezilor |

[Ghidul integrării](../docs/governance/ATF_Governance_Library.md#source-analysis-and-native-policy) consemnează aceste granițe și acceptanța nativă controlată.
