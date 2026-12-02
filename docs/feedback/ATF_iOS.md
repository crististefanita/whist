# Paritatea iOS cu Android

## Pe scurt

Aplicația iOS locală reutilizează interfața comună completă și motorul TeaVM. IOS-01 și IOS-02 urmăresc acceptanța Android–iOS rămasă; ingineria în simulator local nu activează semnarea, distribuția sau politica de release iOS suspendată.

<a id="ios-presentation-parity"></a>

## IOS-01 — acceptanța vizuală rămasă

| Graniță | Criteriu rămas | Responsabil |
|---|---|---|
| Masa pereche | Comparați antetul, atuul, locurile, cărțile din mână/de pe masă și zonele de atingere pe același checkpoint legal și viewport logic disponibil, în RO/EN cu text normal/mărit. Normalizați sloturile Android și fețele desenate WebKit înaintea comparației. | Prezentarea comună și adaptorul nativ |
| Viewportul mâinii dense | Comparați originea inițială a derulării evantaiului pe aceeași mână ordonată, scară a textului și viewport. Accesul la ambele cărți de capăt nu demonstrează aceeași centrare inițială. | Adaptoarele mâinii |
| Glife native | Calificați rolurile explicite de cerneală pentru fețe/atu pe capturi native. Un selector de prezentare sau același ID de carte nu demonstrează același font de rezervă, forma glifei sau limitele desenate. | Adaptoarele de randare |
| Comportament temporal | Comparați stările intermediare de ridicare umană, depunere AI și colectare, inclusiv ultima levată. Atingerea scorului demonstrează încheierea parcursului; nu demonstrează aceeași animație intermediară. | Redarea și acceptanța platformei |
| Ecranele funcțiilor | Comparați profilul, setările, realizările, clasamentele, scorul și istoricul randate cu Android. Depozitele de componente și verificările de repornire a procesului nu înlocuiesc măsurătorile ecranelor rămase. | Adaptoarele funcțiilor |

Selectorii nativi de accesibilitate trebuie să admită rolul semantic real al unui control de licitație selectat, păstrând aserțiunile de atingere și încadrare. Păstrați eșecul selectorului separat de un defect de randare observat; niciunul nu poate schimba tacit rezultatul original al testului.

<a id="ios-conformance-parity"></a>

## IOS-02 — verificarea pereche rămasă

| Graniță | Completare necesară |
|---|---|
| Rolurile observațiilor | Legați aserțiunile pereche rămase de dreptunghiuri logice numite, roluri de text și checkpointuri legale. Păstrați valorile originale așteptate/observate și distingeți fețele desenate de containerele accesibile. |
| Corespondența adaptoarelor | Păstrați ID-urile cazurilor și identitățile fixture-urilor comune, exercitând fiecare adaptor real. Adăugați numai comparațiile lipsă de rol sau ciclu de viață; reutilizați rezultatele admise pentru responsabilii neschimbați. |
| Acceptanță randată | Atașați capturile native originale la pași scurți auditabili și consemnați explicit orice diferență. Execuția nativă, succesul pe gazdă și amprentele egale ale bundle-ului rămân fapte distincte. |

Parcursul local limitat acoperă jocul manual și AutoGame, scorul/istoricul și restaurarea profilului după terminarea procesului. Păstrați aceste verificări de flux separat de criteriile rămase de randare pereche și animație intermediară; nu extindeți E2E într-o matrice de rezoluții.

Ediția de browser HTTPS instalabilă are responsabilitate separată de livrare: resurse legate de surse, admiterea cache-ului complet și păstrarea locală a profilului/checkpoint-ului. Instalarea în browser nu închide niciun ID de paritate nativă și nu activează semnarea/distribuția Apple. Păstrați parcursul Safari public independent de dovezile WebKit incluse în aplicație.

## Închidere și responsabilitate

- Păstrați ambele ID-uri părinte deschise cât lipsesc observații Android–iOS necesare sau există diferențe; eliminați numai subcriteriile demonstrate.
- Păstrați commitul sursă, amprenta intrărilor deținute, toolchain-ul nativ și rezultatul original pentru fiecare rezultat. Un parcurs reutilizat își păstrează identitatea originală.
- Actualizați ghidul responsabil cu mecanisme durabile; păstrați rulările, capturile și istoricul investigației în dosarul extern.
- Calificarea în simulator nu demonstrează instalarea pe dispozitiv fizic, semnarea sau distribuția.

[Implementare nativă și selecția testelor](../../ios/README.md) · [Politica platformei](../platform/ATF_iOSDelivery.md) · [Strategia comună de testare](../testing/ATF_TestingGuide.md)
