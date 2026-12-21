# DEKA · Fixture-ul pentru selecția cititorilor

## Pe scurt

Fixture-ul Whist urmează traseul documentat în matricea Chess, de la proprietarul sursei la perimetrul executabil exact și la dovezile păstrate.

Fixture-ul compus inițial atribuia un sigiliu modificat unui cititor fără sigiliu admis și aștepta trei grupuri. Proba inițială a selectat toate cele șapte. Fixture-ul corectat folosește un cititor admis pentru cazul cu sigiliu revizuit.

## Controale

| Control | Selecție așteptată |
| --- | --- |
| Schimbare doar de cod în cititorul Android | Trei grupuri rulează și patru reutilizează rapoartele originale. |
| Schimbare de cod și actualizarea sigiliului revizuit pentru cititorul de guvernanță a documentației | Aceleași trei grupuri rulează. Celelalte patru păstrează octeții originali ai rapoartelor Extent și ai recipiselor, inclusiv identitățile JUnit. |
| Schimbare de sigiliu fără cititor corespondent | Rulează toate cele șapte grupuri. |

- [Recipisa de calificare](evidence/qualification.json)
- [Calificarea reutilizării documentației prin Maven](evidence/maven-documentation-reuse.json)
- [Arhitectura executabilă Whist](../../docs/governance/ATF_ExecutableKnowledge.md)
- [Matricea executabilă Chess](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)
