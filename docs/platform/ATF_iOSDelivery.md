# Starea livrării iOS

## Pe scurt

APK-ul Whist este un pachet Android și nu se poate instala pe iPhone sau iPad.
Aplicația iOS include interfața comună completă și motorul TeaVM în WKWebView,
cu admitere nativă a resurselor, livrare locală și stocare persistentă. Regulile
Java comune rămân sursa AI-ului, licitării, scorului și checkpoint-urilor;
J2ObjC este limitat la testele de referință.

## Instalare în browser pe iPhone

Ediția Web publică este traseul de instalare pentru utilizatori pe iPhone și iPad: deschide Whist în Safari și adaugă-l pe ecranul principal ca aplicație Web. Motorul local complet și cache-ul de resurse verificate permit jocul după prima încărcare online. Profilurile și checkpoint-urile salvate aparțin stocării acelui browser/aplicații, nu unui cont Apple sau GitHub. [Instalare, admitere offline și limite de stocare](../../atf-ui-browser/README.md#instalare-pe-iphone-android-sau-desktop)

Acest traseu de livrare este separat de aplicația nativă de simulator și de porțile distribuției Apple. APK-ul rămâne exclusiv Android.

## Starea release-ului

- Distribuția iOS nativă este pusă în așteptare; politica executabilă consemnează
  `platforms.ios.status = PARKED` și `activeReleaseGate = false`.
- Planurile release-urilor curente califică numai Android. Un APK Android nu este
  dovadă de suport iOS.
- Workflow-ul nativ păstrat și porțile iOS definite nu fac parte din calificarea
  release-urilor active.

## Criterii de reactivare

Reactivarea cere o modificare revizuită a politicii și porți native de livrare
calificate. Înainte de activarea platformei, verificați toolchain-ul Apple și
disponibilitatea runner-elor, păstrați o cale completă de teste native, produceți
artefactul Apple declarat și validați separat semnarea și distribuția față de
Android. Politica trebuie apoi să declare explicit iOS ca platformă activă de
release; documentația sau un release Android reușit nu pot face acest lucru implicit.

[Workflow-ul iOS](../../.github/workflows/ios.yml) separat execută verificări native
de inginerie: admite un bundle de interfață legat de surse, rulează comparațiile
comune de conformitate în Workerul WebKit real, verifică independent motorul
de referință tradus și rulează un parcurs iPhone scurt cu capturi. Jocul se execută local în aplicație; runner-ul furnizează Mac-ul și
Xcode-ul folosite pentru calificare. O astfel de rulare nu califică un release cât
timp politica marchează iOS drept pus în așteptare.

[Versiuni Apple](https://developer.apple.com/news/releases/) ·
[Cerințe de sistem Xcode](https://developer.apple.com/xcode/system-requirements/) ·
[Proiectul și limitele J2ObjC](https://github.com/google/j2objc)

## Limitele livrării

Înainte de activarea distribuției, construiți și testați aplicația nativă pe un commit
revizuit, păstrați rezultatul simulatorului, apoi calificați separat semnarea,
instalarea pe dispozitive fizice și canalul Apple de distribuție ales. Păstrați
`xcarchive` sau IPA-ul rezultat și dovezile lui distincte de APK-ul Android și
receipt-urile release-ului.

[Livrarea Android](ATF_AndroidDelivery.md) · [Adaptorul iOS local](../../ios/README.md)
