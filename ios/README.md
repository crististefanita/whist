# Aplicația iOS locală

## Pe scurt

Aplicația iOS găzduiește interfața Whist comună completă în WKWebView. Motorul TeaVM inclus folosește regulile și prezentarea Java existente, iar codul nativ deține admiterea resurselor, livrarea pe loopback, zonele sigure și ciclul de viață WebKit. Jocul nu încarcă site-ul public și nu cere un backend de joc.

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
<summary>Legendă — responsabilități la execuție și verificare</summary>

Aplicația de producție conține rendererul comun, fonturile, cărțile și motorul. Puntea Java–nativ anterioară și GameStore sunt limitate la ținta de teste de referință; nu sunt un al doilea runtime de producție. RAG rămâne suspendat pentru iOS cât timp se califică acest adaptor local.

</details>

## Interfață legată de surse

| Responsabil | Contract |
|---|---|
| [Pregătirea bundle-ului](scripts/Build-SharedInterface.ps1) | Reutilizați un artefact Pages admis numai când amprenta intrărilor de producție coincide; altfel construiți aceeași interfață din surse. |
| [Admiterea manifestului](scripts/shared-interface.mjs) | Sigilați și verificați fiecare resursă, octeții și intrările sursă. Modificările editoriale sau ale învelișului nativ nu invalidează intrările neschimbate ale rendererului. |
| [Admiterea nativă](WhistLab/SharedInterfaceBundle.swift) | Respingeți conținutul lipsă, modificat, din afara perimetrului sau neinventariat înainte de încărcarea WebKit. |
| [Gazda resurselor locale](WhistLab/LocalAssetHost.swift) | Serviți numai fișiere admise pe loopback IPv4; originea fixă păstrează stocarea locală între porniri. Un conflict de port este o eroare, niciodată o nouă origine pentru profil. |
| [Controlerul WebKit](WhistLab/WebGameController.swift) | Păstrați o singură suprafață WebKit, stocarea persistentă a site-ului și navigarea locală. Comenzile jocului se execută în Workerul real. |

Interfața existentă deține meniurile, selecția explicită RO/EN, validarea profilului, realizările, notificările, clasamentele, AutoGame, punctajul și istoricul. Geometria mesei, tipografia, fețele cărților, ridicarea și colectarea rămân în adaptorul comun; iOS nativ nu le redefinește constantele.

## Build și verificare locală

Un Mac cu Xcode și un simulator iPhone instalat rulează aplicația nativă. Workflow-ul separat pregătește interfața comună pe Windows, verifică din nou amprenta pe macOS și rulează componentele plus un singur parcurs UI de două mâini.

```sh
node ios/scripts/shared-interface.mjs verify "$PWD" "$PWD/ios/build/SharedInterface"
export WHIST_SHARED_INPUT=$(node -p "JSON.parse(require('fs').readFileSync('ios/build/SharedInterface/bundle-provenance.json')).inputFingerprint")
xcodegen generate --spec ios/project.yml --project ios
IOS_DEVICE=$(python3 ios/scripts/select-simulator.py)
xcodebuild build -project ios/WhistLab.xcodeproj -scheme WhistLab \
  -destination "platform=iOS Simulator,id=$IOS_DEVICE" \
  -derivedDataPath /absolute/external/build WHIST_SHARED_INPUT="$WHIST_SHARED_INPUT" CODE_SIGNING_ALLOWED=NO
xcrun simctl install "$IOS_DEVICE" /absolute/external/build/Build/Products/Debug-iphonesimulator/WhistLab.app
xcrun simctl launch "$IOS_DEVICE" ro.whistlab.app.ios
open -a Simulator
```

Pentru ținta completă de teste de referință, pregătiți distribuția J2ObjC fixată și rulați [pregătirea de referință](scripts/prepare-shared-core.sh) înainte de generarea proiectului. Ținta aplicației fără teste nu are nevoie de motorul de referință. Workflow-ul păstrează rezultatele native, comparațiile de componentă, capturile și aplicația pentru simulator.

## Limitele testelor

| Strat | Responsabilitate |
|---|---|
| Unitare pe gazdă | Selecția intrărilor de producție, admiterea octeților/inventarului, extragerea sigură a artefactelor și selecția simulatorului. |
| Componente comune | Aceleași checkpoint-uri legale și comparații executabile acoperă recomandarea, alegerea manuală, numele Unicode, scorul, istoricul, rejucarea, realizările și clasamentele. |
| Componente native | Exercită Workerul WebKit real, restricțiile bundle-ului, originea locală și stocarea. Combinațiile rămân în principal în suitele comune de geometrie. |
| E2E nativ | Un singur parcurs lizibil la patru jucători: profil, mână manuală, mână AutoGame, rezultate, terminare și redeschidere; cel mult patru capturi normale. |
| Componente de referință | Motorul tradus și formatul checkpoint-ului prototipului rămân verificate independent, fără a înlocui rendererul de producție. |

Implementarea și calificarea sunt distincte. [IOS-01 și IOS-02](../docs/feedback/ATF_iOS.md) rămân deschise pentru acceptanța Android–iOS lipsă sau nemăsurată; bundle-ul comun singur nu demonstrează geometrie desenată egal pe orice dispozitiv.

[Scopul platformei](../docs/platform/ATF_iOSDelivery.md) · [Strategia comună de testare](../docs/testing/ATF_TestingGuide.md) · [WKWebView](https://developer.apple.com/documentation/webkit/wkwebview)
