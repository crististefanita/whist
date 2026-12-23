# Chenarele măsurate pe Web și reutilizarea paletei

## Pe scurt

Proba folosește workerul din pachetul Whist Pages și un consumator al serverului comun, cu politica implicită pentru chenare. Consumatorul își păstrează propria suprafață și împrumută paleta Whist.

## Dovezi

- Workerul din pachetul Pages a mărit fiecare chenar cu 15 pixeli logici când intrarea a crescut cu 12 pixeli. O probă separată a mărit rezerva etichetei de acțiune și înălțimea minimă a mesei, păstrând înălțimea chenarelor.
- În Edge, pe aceeași partidă restaurată cu patru locuri, consumatorul implicit a păstrat geometria mesei, a mâinii și a locurilor după aplicarea paletei Whist complete. Culoarea s-a schimbat. Intrările de măsurare au păstrat chenarele de 55 de pixeli în modul implicit și au produs chenare de 127 de pixeli în controlul cu activare explicită.
- Testul normal al adaptorului și contractul Pages au trecut. Recipisa identifică pachetul Pages, rendererul comun și cele trei capturi originale.

- [Recipisa de calificare](evidence/qualification.json)
- [Prezentarea în browser](../../../docs/platform/ATF_BrowserPresentation.md)
