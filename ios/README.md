# Aplicația iOS locală

## Pe scurt

Aplicația iOS găzduiește interfața Whist comună completă în WKWebView. Motorul TeaVM inclus folosește regulile și prezentarea Java existente, iar codul nativ deține admiterea resurselor, livrarea pe loopback, zonele sigure, adaptarea textului, programarea cadrelor și ciclul de viață WebKit. Jocul nu încarcă site-ul public și nu cere un backend de joc.

## Arhitectură

```mermaid
flowchart LR
    Java["Reguli și prezentare Java comune"] -->|compilează| UI["Bundle UI local admis"]
    UI -->|randează prin| Browser["Adaptor browser"]
    UI -->|randează prin| IOS["Adaptor WKWebView"]
    Reference["Motor de referință J2ObjC"] -->|compară cu| Tests["Teste native de conformitate"]
    UI -->|exercită| Tests
```

<details>
<summary><strong>Legendă — responsabilități la execuție și verificare</strong></summary>

- Aplicația de producție conține rendererul comun, fonturile, cărțile și motorul.
- Puntea Java–nativ anterioară și GameStore sunt limitate la ținta de teste de referință; nu sunt un al doilea runtime de producție.
- RAG rămâne suspendat pentru iOS cât timp se califică acest adaptor local.

</details>

## Interfață legată de surse

| Responsabil | Contract |
|---|---|
| [Pregătirea bundle-ului](scripts/Build-SharedInterface.ps1) | Reutilizați un artefact Pages admis numai când amprenta intrărilor de producție coincide; altfel construiți aceeași interfață din surse. |
| [Admiterea manifestului](scripts/shared-interface.mjs) | Sigilați și verificați fiecare resursă, octeții și intrările sursă. Modificările editoriale sau ale învelișului nativ nu invalidează intrările neschimbate ale rendererului. |
| [Admiterea nativă](WhistLab/SharedInterfaceBundle.swift) | Respingeți conținutul lipsă, modificat, din afara perimetrului sau neinventariat înainte de încărcarea WebKit. |
| [Gazda resurselor locale](WhistLab/LocalAssetHost.swift) | Serviți numai fișiere admise pe loopback IPv4; originea fixă păstrează stocarea locală între porniri. Un conflict de port este o eroare, niciodată o nouă origine pentru profil. |
| [Controlerul WebKit](WhistLab/WebGameController.swift) | Păstrați o singură suprafață WebKit, stocarea persistentă a site-ului și navigarea locală. Adaptați dimensiunea nativă a textului și inactivitatea scenei prin rendererul comun și controlul AutoGame; comenzile jocului se execută în Workerul real. |

Pregătirea exclude numai metadatele de publicare Pages validate și înregistrează excluderea în proveniență. Resursele de execuție lipsă, modificate sau goale rămân erori.

Interfața existentă deține meniurile, selecția explicită RO/EN, validarea profilului, realizările, notificările, clasamentele, AutoGame, punctajul și istoricul. Geometria mesei, tipografia, fețele cărților, ridicarea și colectarea rămân în adaptorul comun; iOS nativ nu le redefinește constantele.

## Build și verificare locală

Un Mac cu Xcode și un simulator iPhone instalat rulează aplicația nativă. Workflow-ul separat pregătește interfața comună pe Windows, verifică din nou amprenta pe macOS și rulează componentele, un parcurs UI de două mâini și o probă scurtă de randare cu checkpoint comun.

Înaintea comenzilor pe Mac, obțineți `SharedInterface` din workflow-ul nativ sau pregătiți-l pe Windows cu PowerShell 7, Java 21, Maven și wrapperul Gradle. Setați `$WorkRoot` la un director extern de pregătire:

```powershell
.\ios\scripts\Build-SharedInterface.ps1 -WorkRoot $WorkRoot -TryPagesReuse
```

Copiați directorul admis `SharedInterface`, inclusiv `bundle-provenance.json`, în `ios/build/SharedInterface` pe un checkout Mac al aceluiași commit sursă. Verificarea de mai jos respinge un bundle cu alte intrări de producție. Xcode și XcodeGen trebuie instalate înainte de generarea proiectului; proiectul generat și directorul de pregătire pot fi refăcute.

```sh
node ios/scripts/shared-interface.mjs verify "$PWD" "$PWD/ios/build/SharedInterface"
export WHIST_SHARED_INPUT=$(node -p "JSON.parse(require('fs').readFileSync('ios/build/SharedInterface/bundle-provenance.json')).inputFingerprint")
xcodegen generate --spec ios/project.yml --project ios
IOS_DEVICE=$(python3 ios/scripts/select-simulator.py)
xcodebuild build -project ios/WhistLab.xcodeproj -scheme WhistLab \
  -destination "platform=iOS Simulator,id=$IOS_DEVICE" \
  -derivedDataPath /absolute/external/build WHIST_SHARED_INPUT="$WHIST_SHARED_INPUT" CODE_SIGNING_ALLOWED=NO
xcrun simctl boot "$IOS_DEVICE" || true
xcrun simctl bootstatus "$IOS_DEVICE" -b
xcrun simctl install "$IOS_DEVICE" /absolute/external/build/Build/Products/Debug-iphonesimulator/WhistLab.app
xcrun simctl launch "$IOS_DEVICE" ro.whistlab.app.ios
open -a Simulator
```

Pentru ținta completă de teste de referință, pregătiți distribuția J2ObjC fixată și rulați [pregătirea de referință](scripts/prepare-shared-core.sh) înainte de generarea proiectului. Ținta aplicației fără teste nu are nevoie de motorul de referință. Workflow-ul păstrează rezultatele native, comparațiile de componentă, capturile și aplicația pentru simulator.

- Selectați `test_scope=complete` pentru întreaga colecție nativă inclusă în aplicație. `ui-only` rulează ambele cazuri UI native, `journey-only` rulează parcursul funcțional, iar `renderer-only` rulează componentele bundle/runtime și randarea pereche. După publicarea Pages reușită, selectați `safari-only` pentru o mână pe site-ul public și restaurarea profilului/scorului după repornirea Safari; aceasta nu califică aplicația inclusă sau distribuția Apple.
- Safari public folosește o singură sesiune XCTest: gazda deschide URL-ul HTTPS inițial prin `simctl`, apoi terminarea/lansarea prin XCTest de încredere verifică persistența. `UIApplication.shared.open` din runnerul UI nu este de încredere pentru cereri URL între aplicații. Originea publică și originea loopback inclusă păstrează date locale separate.
- Calificarea parțială cere rezultate admise separat pentru responsabilii omiși, cu aceleași intrări protejate de producție/test și același toolchain. Scopul selectat nu pretinde că au fost rerulate cazurile omise.
- Inițializarea Accessibility poate fi recuperată o singură dată înainte de începerea oricărui caz UI, păstrând logul și rezultatul eșuate; lansatorul nu repetă cazurile începute sau aserțiunile eșuate, iar limitele fiecărui test rămân neschimbate. Execuția și recuperarea internă Xcode rămân în rezultatul original.

## Adaptare nativă și precondiții comune

- Dimensiunea preferată a textului UIKit se mapează la scala logică a rendererului comun, folosind aceeași intrare la admiterea documentului și la actualizările ulterioare. Inactivitatea scenei debifează AutoGame prin controlul existent; o comandă acceptată rămâne aplicată, iar revenirea nu repornește deciziile umane automate.
- Adaptorul nativ limitează așteptarea cadrelor în timpul redării mutărilor acceptate. Callback-urile întârziate nu pot dubla un pas; browserele obișnuite își păstrează propriul ceas de cadre. Fețele cărților cer simboluri text monocrome, iar atuul păstrează rolul de prezentare Android aprobat; niciunul nu schimbă identitatea cărții sau numele accesibile.
- Centrați banda de licitații care depășește lățimea numai după montarea și măsurarea ecranului. Păstrați valoarea recomandată, ignorați controalele detașate după callback-uri întârziate și păstrați derularea manuală ulterioară.
- Păstrați dimensiunile CSS calculate brute și declarați limita subpixel a serializării în aserțiunile de măsurare. Cazurile negative trebuie să respingă abaterile reale ale scării; limita nu redefinește dimensiunea aplicației.
- Fixture-urile de pornire disponibile numai în Debug admit un singur profil versionat cu dimensiune limitată și o limbă explicită. Identificatorul invocării împiedică reaplicarea la reîncărcare; buildurile de producție omit acest port de test.
- Aceleași checkpoint-uri legale sunt consumate de componentele Worker pe gazdă și nativ, precum și de observațiile pereche Android/iPhone. Limitele viewport-ului și insets-urile sistemului rămân separate de coordonatele portabile; capturile nu înlocuiesc componentele de geometrie.
- Comparați același rol al observației: accesibilitatea Android poate expune întregul slot al cărții, inclusiv spațiul de ridicare, iar WebKit expune fața desenată. Normalizați explicit limitele slotului și feței înaintea comparării; semantica diferită a containerelor nu este o regresie a dimensiunii cărții.

## Limitele testelor

| Strat | Responsabilitate |
|---|---|
| Unitare pe gazdă | Selecția intrărilor de producție, admiterea octeților/inventarului, extragerea sigură a artefactelor și selecția simulatorului. |
| Componente comune | Aceleași checkpoint-uri legale și comparații executabile acoperă recomandarea, alegerea manuală, numele Unicode, scorul, istoricul, rejucarea, realizările și clasamentele. |
| Componente native | Exercită Workerul WebKit real, restricțiile bundle-ului, originea locală, stocarea, meniurile montate și redarea jucător–AI. Combinațiile rămân în principal în suitele comune de geometrie. |
| E2E nativ | Un parcurs lizibil la patru jucători pentru profil, joc manual/AutoGame, scor/istoric și redeschidere; un caz de acceptanță cu checkpoint comun pentru randare RO/EN normală și mărită, inclusiv acces orizontal la o mână lungă. Fiecare caz păstrează cel mult patru capturi normale. |
| Componente de referință | Motorul tradus și formatul checkpoint-ului prototipului rămân verificate independent, fără a înlocui rendererul de producție. |

Implementarea și calificarea sunt distincte. [IOS-01 și IOS-02](../docs/feedback/platform/ATF_iOS.md) rămân deschise pentru acceptanța Android–iOS lipsă sau nemăsurată; bundle-ul comun singur nu demonstrează geometrie desenată egal pe orice dispozitiv.

[Scopul platformei](../docs/platform/ATF_iOSDelivery.md) · [Strategia comună de testare](../docs/testing/ATF_TestingGuide.md) · [WKWebView](https://developer.apple.com/documentation/webkit/wkwebview)
