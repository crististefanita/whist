# Calificarea Game Core pe Gradle implicit

## Pe scurt

Gradle selectează întreaga populație de 660 de teste `:game-core:test`. Raportul Extent canonic confruntă fiecare invocare și verdict cu rezultatele JUnit originale.

## Punctele de contract

Prefixul public neutru reproduce cele șase estimări înghețate RoundSix. Un final forțat de două levate verifică separat punctajul ponderat și normalizat după licitații și frecvența contractului exact. Controalele negative detectează ponderile uniforme și interpretarea frecvenței ca punctaj.

## Publicarea raportului

Taskul implicit al motorului randează raportul complet la închiderea workerului și admite o publicare nouă înainte de verificarea JUnit și HTML. Proba adaptorului urmărește o invocare eșuată urmată de una trecută, iar selecțiile cu checkpointuri își păstrează contractul de publicare intermediară.

## Ajutorul publicat

Fiecare ediție verifică ghidul publicat în limba locală și folosește ghidul înghețat din cealaltă ediție pentru a doua limbă. Testele verifică separat modificări ale obligației de a pune atu și ale acordării celor 500 de puncte.

## Dovezi

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul raportării Gradle](../../../docs/testing/components/ATF_GradleComponents.md#reguli-politici-și-memorie)
