# Paritatea iOS cu Android

## Pe scurt

Adaptorul iOS local include acum interfața comună completă și motorul TeaVM în WKWebView. Calificarea nativă a adaptorului este în curs; reutilizarea surselor nu demonstrează paritatea completă a randării Android. RAG rămâne neschimbat.

<a id="ios-presentation-parity"></a>

## Implementarea guvernată a adaptorului

Implementarea folosește rendererul comun complet existent, în locul unei a doua interfețe de joc SwiftUI. Motorul TeaVM inclus și modulele existente pentru meniu, masă, profil, realizări, clasamente și istoric rulează local în WKWebView. Codul nativ deține numai admiterea resurselor incluse, livrarea pe loopback, măsurarea zonelor sigure, adaptarea textului, programarea limitată a cadrelor, ciclul de viață WebKit și originea locală persistentă.

```mermaid
flowchart LR
    Rules["Reguli și prezentare Java comune"] -->|compilează| Bundle["Bundle UI local legat de surse"]
    Bundle -->|randează prin| Web["Adaptor browser"]
    Bundle -->|randează prin| IOS["Adaptor WKWebView"]
    Rules -->|proiectează prin| Android["Renderer Android"]
    Cases["Cazuri comune de componentă"] -->|verifică| Bundle
    Cases -->|verifică| Android
```

<details>
<summary>Legendă — comportament reutilizat și responsabilitate nativă</summary>

Bundle-ul conține motorul, fonturile, cărțile și resursele interfeței; nu accesează site-ul public în timpul jocului. Gazda nativă servește numai fișiere incluse admise pe loopback, păstrează originea stabilă pentru stocarea locală și respinge navigarea externă. Puntea nativă anterioară rămâne suport pentru teste de referință, nu un al doilea motor de producție.

</details>

| Control | Verificare necesară înainte de închidere |
|---|---|
| Proveniența bundle-ului | Comparați intrările de producție deținute și hash-ul fiecărui fișier inclus; respingeți resursele lipsă, modificate, din afara perimetrului sau neinventariate înainte de încărcarea WebKit. Modificările numai în documentație nu trebuie să invalideze un bundle neschimbat al rendererului. |
| Execuție exclusiv locală | Porniți fără backend de joc sau navigare la site-ul public. Restricționați cererile HTTP la spațiul resurselor incluse și păstrați încărcarea Workerului, modulelor și fonturilor pe aceeași origine. |
| Stare locală durabilă | Redeschideți aceeași origine după terminarea procesului și păstrați numele, limba, checkpoint-ul, ID-urile/progresul realizărilor și clasamentele. Respingeți portul local ocupat, fără alegerea silențioasă a unei noi origini de stocare. |
| Acoperire la execuție | Reutilizați componentele motorului compilat și rendererului pentru combinații. Componentele native exercită Workerul real, stocarea, meniurile montate ale rezultatelor și redarea jucător–AI; un parcurs UI scurt acoperă configurarea, jocul manual/AutoGame, scorul/istoricul și redeschiderea. |
| Acceptanță vizuală | Măsurați un checkpoint și un viewport logic identice pe Android și iOS, inclusiv zonele sigure, RO/EN și textul mărit. Păstrați IOS-01/IOS-02 deschise pentru orice suprafață nemăsurată sau diferită. |

[WKWebView](https://developer.apple.com/documentation/webkit/wkwebview) · [Excepția ATS locală](https://developer.apple.com/documentation/bundleresources/information-property-list/nsapptransportsecurity/nsallowslocalnetworking)

## Responsabilitatea acceptanței

| ID | Responsabil | Poartă înainte de închidere |
|---|---|---|
| IOS-01 | Responsabilii adaptorului iOS și ai prezentării comune | Interfață locală completă plus observații Android/iOS pereche pentru geometrie, glife, controale, animații și funcții locale persistente. |
| IOS-02 | Responsabilii verificării de componentă și native | ID-uri de caz comune și checkpoint-uri legale, execuție reală pe platformă, comparații explicite așteptat/obținut și un parcurs nativ scurt cu capturi legate de surse. |

Fiecare rezultat păstrează commitul sursă, amprenta intrărilor deținute, toolchain-ul nativ și rezultatul original al testului. Un caz eșuat sau neexecutat pe platformă rămâne deschis; porțile Android, Web și de release neafectate nu sunt slăbite. Calificarea în simulator nu demonstrează instalarea sau distribuția pe dispozitive fizice.

## IOS-01 — prezentare reutilizabilă și paritate funcțională completă

| Limită | Diferența actuală | Închidere necesară |
|---|---|---|
| Masă și cărți | Adaptorul WKWebView consumă acum modulele comune de geometrie, desen al cărților, actor și tipografie; proporțiile și glifele native cer calificare. | Consumați contractul portabil de prezentare printr-un renderer iOS. Comparați același checkpoint public, spațiul logic disponibil, limba și scara textului; măsurați locurile, cărțile din mână/de pe masă, antetul, atuul, etichetele și zonele tactile. |
| Actor și colectare | Temporizarea comună, ridicarea, colectarea și AutoGame sunt incluse acum; planificarea și anularea native cer acceptanță. | Prezentați fiecare mutare acceptată cu contractul comun de temporizare și colectare. Acoperiți callback-uri întârziate, anulare manuală, pauză/reluare și ultima levată înainte de scor. |
| Meniuri și configurare | Meniul principal comun, valorile inițiale Oh Hell și selecția explicită RO/EN persistentă sunt implementate; traseul nativ de meniu și tastatură se califică. | Reutilizați conținutul meniurilor, valorile inițiale și selecția explicită RO/EN persistentă. Păstrați navigarea, validarea numelui, opțiunile reținute și continuarea jocului. |
| Funcții locale | Proprietarii existenți ai profilului, checkpoint-ului, realizărilor, notificărilor și clasamentelor sunt incluși; durabilitatea la repornirea procesului nativ se califică. | Adaptați repository-urile existente, catalogul, progresul și admiterea idempotentă a rezultatelor la stocarea locală iOS; păstrați proprietarul comenzilor și recuperarea coruperii. |
| Scor și istoric | Ruta comună de calcul al scorului, grila istoricului, diagonala licitației ratate și dreptunghiul de serie sunt incluse; randarea nativă trebuie observată. | Reutilizați proiecția și marcajele de scor/istoric, inclusiv totalurile cumulative, premiile/penalizările după cinci mâini și ultima mână. |

Nu reproduceți geometria Android prin constante Swift independente și nu declarați paritate vizuală din egalitatea hash-urilor surselor. Proiecția punții poate trece când rendererul, navigarea sau funcția de stocare lipsește.

| Limita de randare rămasă | Corecția și regresia necesare |
|---|---|
| Viewport-ul inițial al benzii de licitare | Licitația recomandată poate rămâne în afara zonei vizibile după confirmarea unei vederi pregătite în WebKit. Restabiliți vizibilitatea recomandării după layout-ul confirmat; păstrați derularea manuală ulterioară și nu schimbați recomandarea selectată. Acoperiți o mână lungă cu depășire și una scurtă fără depășire. |
| Desenul simbolului de atu | Rendererul inclus cere simboluri monocrome ca text, în timp ce zona de atu Android livrată poate folosi desenul emoji al platformei. Definiți un contract explicit reutilizabil pentru simbolul de atu și comparați aceeași culoare la text normal/mărit; nu schimbați implicit referința Android aprobată și nu deduceți identitatea simbolurilor din ID-uri de cărți egale. |

<a id="ios-conformance-parity"></a>

## IOS-02 — cazuri comune de conformitate și acceptanță nativă

| Nivel | Mecanism necesar | Limita dovezii |
|---|---|---|
| Componente comune | Un singur set de checkpoint-uri legale, scripturi de acțiuni, valori așteptate de scor/istoric și observații normalizate de prezentare, evaluate prin adaptoarele Android și iOS. | Aceleași ID-uri, precondiții și comparații evaluate așteptat/obținut. Acțiunile lipsă pe o platformă rămân eșecuri explicite sau cazuri neimplementate, niciodată omisiuni reușite. |
| Componente de traducere | Rulați regresiile de stare, validare și checkpoint pe motorul tradus și pe motorul JVM original. | Testele Java nu demonstrează semantica nativă pentru constructori, egalitate, colecții sau numere. Păstrați identitatea sursei/copiei adaptate și toolchain-ul nativ exact. |
| Randare | Coordonate logice și roluri de text comune, urmate de probe native pereche mici. O mână lungă poate derula orizontal ca referința Android; verificați încadrarea verticală și accesul, fără a cere toate cărțile vizibile simultan. | Folosiți aceeași mână, același viewport, RO/EN și text normal/mărit; comparați limitele conținutului, rangurile cărților, tăierea și capturile randate. Chrome-ul de sistem și zonele sigure se măsoară separat. |
| E2E | Parcursuri locale scurte pentru meniu/configurare, joc manual și automat până la scor, istoric și redeschidere/reluare. | Cel mult două mâini pe parcurs sanity. Păstrați pașii, aserțiunile și capturile inline; combinațiile de rezoluții/jucători aparțin în principal componentelor. |

Catalogul comun de fixture-uri furnizează așteptările recomandării Android, stări salvate legale și scoruri JVM evaluate independent. Același driver executabil de conformitate rulează pe gazdă și în Workerul WebKit nativ; testele de referință ale motorului tradus rămân separate. IOS-02 se închide numai după execuția nativă și acceptanța randată pereche, nu din fișiere sursă egale sau o rulare reușită pe gazdă.

[Implementarea nativă](../../ios/README.md) · [Contractele Android](ATF_Android.md) · [Prezentarea portabilă](ATF_CardUi_Extraction.md) · [Strategia de testare](../testing/ATF_TestingGuide.md)
