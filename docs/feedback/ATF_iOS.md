# Paritatea iOS cu Android

## Pe scurt

Aplicația iOS locală include motorul comun de reguli prin J2ObjC și îl prezintă printr-o interfață SwiftUI de bază. Nu este un port Android complet funcțional sau echivalent vizual. Reușita în simulator califică numai comenzile, starea și parcursul exercitate efectiv; RAG rămâne neschimbat.

<a id="ios-presentation-parity"></a>

## IOS-01 — prezentare reutilizabilă și paritate funcțională completă

| Limită | Diferența actuală | Închidere necesară |
|---|---|---|
| Masă și cărți | SwiftUI folosește un rezumat cu derulare verticală, cadre fixe pentru cărți și fețe din text; Android folosește geometria comună a mesei, desenul cărților, marcajele actorului și tipografia. | Consumați contractul portabil de prezentare printr-un renderer iOS. Comparați același checkpoint public, spațiul logic disponibil, limba și scara textului; măsurați locurile, cărțile din mână/de pe masă, antetul, atuul, etichetele și zonele tactile. |
| Actor și colectare | Puntea iOS avansează acțiunile calculatorului într-un singur apel; nu expune secvența de animație Android sau anularea AutoGame. | Prezentați fiecare mutare acceptată cu contractul comun de temporizare și colectare. Acoperiți callback-uri întârziate, anulare manuală, pauză/reluare și ultima levată înainte de scor. |
| Meniuri și configurare | iOS deschide direct configurarea și pornește implicit cu Whist românesc; Android deschide meniul principal și pornește implicit cu Oh Hell. Limba urmează setarea dispozitivului în iOS. | Reutilizați conținutul meniurilor, valorile inițiale și selecția explicită RO/EN persistentă. Păstrați navigarea, validarea numelui, opțiunile reținute și continuarea jocului. |
| Funcții locale | iOS păstrează checkpoint-ul activ, dar nu are rute echivalente pentru profil, realizări, notificări sau clasamente. | Adaptați repository-urile existente, catalogul, progresul și admiterea idempotentă a rezultatelor la stocarea locală iOS; păstrați proprietarul comenzilor și recuperarea coruperii. |
| Scor și istoric | iOS enumeră scorurile și istoricul fără ruta Android de calcul, diagonala licitației ratate sau dreptunghiul din celula de serie. | Reutilizați proiecția și marcajele de scor/istoric, inclusiv totalurile cumulative, premiile/penalizările după cinci mâini și ultima mână. |

Nu reproduceți geometria Android prin constante Swift independente și nu declarați paritate vizuală din egalitatea hash-urilor surselor. Proiecția punții poate trece când rendererul, navigarea sau funcția de stocare lipsește.

<a id="ios-conformance-parity"></a>

## IOS-02 — cazuri comune de conformitate și acceptanță nativă

| Nivel | Mecanism necesar | Limita dovezii |
|---|---|---|
| Componente comune | Un singur set de checkpoint-uri legale, scripturi de acțiuni, valori așteptate de scor/istoric și observații normalizate de prezentare, evaluate prin adaptoarele Android și iOS. | Aceleași ID-uri, precondiții și comparații evaluate așteptat/obținut. Acțiunile lipsă pe o platformă rămân eșecuri explicite sau cazuri neimplementate, niciodată omisiuni reușite. |
| Componente de traducere | Rulați regresiile de stare, validare și checkpoint pe motorul tradus și pe motorul JVM original. | Testele Java nu demonstrează semantica nativă pentru constructori, egalitate, colecții sau numere. Păstrați identitatea sursei/copiei adaptate și toolchain-ul nativ exact. |
| Randare | Coordonate logice și roluri de text comune, urmate de probe native pereche mici. | Folosiți aceeași mână, același viewport, RO/EN și text normal/mărit; comparați limitele conținutului, rangurile cărților, tăierea și capturile randate. Chrome-ul de sistem și zonele sigure se măsoară separat. |
| E2E | Parcursuri locale scurte pentru meniu/configurare, joc manual și automat până la scor, istoric și redeschidere/reluare. | Cel mult două mâini pe parcurs sanity. Păstrați pașii, aserțiunile și capturile inline; combinațiile de rezoluții/jucători aparțin în principal componentelor. |

O fixtură comună pentru recomandarea umană este consumată de componentele JVM și XCTest. Celelalte cazuri XCTest native și un singur parcurs sunt o bază, nu o mapare 1:1 a suitelor Android. Motorul comun oferă reutilizare utilă, dar nu acoperă proprietarii de prezentare și aplicație care lipsesc din iOS.

[Implementarea nativă](../../ios/README.md) · [Contractele Android](ATF_Android.md) · [Prezentarea portabilă](ATF_CardUi_Extraction.md) · [Strategia de testare](../testing/ATF_TestingGuide.md)
