# Concurența adaptorului Android la consumator

## Pe scurt

Adaptorul Android Java real a rulat printr-un endpoint ADB local controlat. Ambele ediții au folosit termene-limită explicite și pozitive, cu implementarea de proces proprie.

## Dovezi

- Doi consumatori au suprapus comenzi pe seriale distincte și au păstrat capturile și acțiunile în directoare de ieșire separate.
- Clientul comun a întors fiecărui apelant rezultatul corect, text sau binar. Fluxul pereche a putut termina atât după eroarea explicită, cât și după întreruperea unui proces.
- Reactorul Maven offline a trecut 18 teste pe `main` și 17 pe `main_RO` pentru intrările relevante ale adaptorului și ale execuției proceselor. Recipisa leagă observațiile, barierele și artefactele de ediția sursei.

- [Recipisa de calificare](evidence/qualification.json)
- [Responsabilitatea testelor Android](../../../docs/testing/ATF_Android.md#suprafețe-testate)
