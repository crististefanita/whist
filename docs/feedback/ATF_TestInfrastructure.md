# Calificarea infrastructurii locale de testare

## Pe scurt

Califică execuția concurentă prin adaptorul Android, pregătirea profilului temporar și costurile RAG rămase.

## Concurența Kitului

[Suportul comun](../../lib/README.TestKit.md#scope-și-integrare) deține primitivele și probele generice. Consumatorul păstrează acceptanța adaptorului Android; transferul nu califică paralelismul și nu închide criteriul.

## Stabilitatea verificării proceselor

### Pregătirea profilului Android temporar

Componentele controlate califică întreruperea și verificările de identitate. Acceptanța profilului nativ rămâne deschisă în [contractul de calificare](../testing/execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar).

[Lansatorul Display](../../scripts/run-whist-responsive-sanity.ps1) trebuie să includă sursele Java din `card-table-names` în pregătirea pentru `-ComponentsOnly`. Închide criteriul când lansatorul standard compilează `PlayerNames` și publică suita Display. Suita a trecut într-o rulare Maven offline separată, cu sursele complete.

## Calificarea costului RAG

Măsoară costurile rămase folosind [configurația cache-ului Maven comun](../../scripts/README.md#precondiții-după-intrare).

| Etapă | Criteriu rămas |
|---|---|
| Android | Măsurați separat așteptarea rezervării, pregătirea profilului, transportul și fluxul. Confruntați fereastra activă pentru a atribui corect întreruperile terțe. [Acceptanța Android](platform/ATF_Android.md) |
| Rapoarte | Măsoară separat verificările pe catalogul real și predarea rapoartelor la rotație. [Registrul raportării](ATF_Reporting.md) |
