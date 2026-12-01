# Aplicația iOS Whist Lab

## Pe scurt

Aplicația iOS include motorul Java comun prin J2ObjC și îl prezintă prin SwiftUI. Jocul rulează local în aplicație, fără server de joc. APK-ul Android rămâne un artefact Android separat.


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Java["Motor Java și punte"] -->|traduce| ObjC["J2ObjC"]
    ObjC -->|leagă în| Swift["SwiftUI"]
    JVM["Verificări JVM ale<br/>punții"] -->|verifică contractul<br/>Java| Java
```

<details>
<summary>Legendă — responsabilitate și limita verificării</summary>

Verificările native de inginerie exercită motorul tradus și aplicația SwiftUI. Verificările JVM ale punții nu demonstrează singure execuția în simulator. Politica de release rămâne în așteptare pentru iOS pe durata calificării acestei căi separate de simulator.

</details>

## Stare

Calea nativă de simulator construiește și verifică jocul local. Activarea release-ului și paritatea completă cu Android au criterii separate de acceptanță.

| Limită | Scop |
|---|---|
| Reguli și decizii | Licitațiile, scorul, adversarii și validarea acțiunilor rămân în motorul Java comun. |
| Adaptor nativ | Expune starea publică și acțiunile validate ale omului, cu un checkpoint local dispozitivului. |
| Release-uri active | Această cale de inginerie nu activează și nu modifică RAG sau comportamentul release-ului Android. |
| Calificare nativă | Valorile toolchain-ului și simulatorului identifică build-ul exercitat; nu sunt o matrice generală de suport. |
| Distribuție | Release-urile active nu includ instalare pe dispozitiv fizic, IPA semnat sau rezultat de distribuție iOS. |
| Paritate Android/Web | Echivalența vizuală și funcțională completă rămâne o limită separată de acceptanță. |

## Limita parității cu Android

Ecranul SwiftUI actual este un adaptor nativ de bază, nu rendererul mesei Android. Regulile comune și o mână locală reușită nu demonstrează egalitatea meniurilor, profilurilor, realizărilor, clasamentelor, AutoGame, animației sau geometriei cărților. [Registrul parității iOS](../docs/feedback/ATF_iOS.md) definește proprietarii lipsă și acceptanța testelor comune.

Recomandarea licitației umane folosește același evaluator avansat ca Android, independent de dificultatea adversarilor. Regresia JVM compară proprietarul efectiv al recomandării Android cu puntea iOS; corespondentul nativ verifică păstrarea rezultatului determinist după traducere. Ambele consumă aceeași [fixtură de conformitate](../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json).

## Structură

| Cale | Rol |
|---|---|
| `WhistLab/` | Interfața SwiftUI, modelul ecranului, checkpoint-ul local și puntea Objective-C. |
| `WhistLabTests/` | Verificări ale motorului tradus și componente izolate pentru checkpoint-ul nativ. |
| `WhistLabUITests/` | Parcurs nativ: licitare, joc, scor, închidere, redeschidere și mâna următoare. |
| `project.yml` | Configurația XcodeGen, identificatorul iOS și deployment target-ul. |
| `scripts/prepare-shared-core.sh` | Traduce sursele Java și verifică artefactele J2ObjC. |
| `scripts/stage-java-sources.py` | Copiază sursele comune în arborele de build iOS și aplică o adaptare de sintaxă protejată pentru compilatorul fixat. |
| `scripts/select-simulator.py` | Selectează un simulator iPhone instalat, compatibil cu Xcode-ul ales, sau eșuează explicit. |
| `../whist-lab-app/ios-bridge/` | API-ul iOS și testele JVM pentru contractul punții. |

## Dezvoltare și verificare

- **Cerințe:** macOS pe Apple silicon, Xcode cu un simulator iOS instalat, JDK 21, XcodeGen și
  J2ObjC 3.1 la commit-ul complet fixat de workflow. Windows nu include Xcode.
- **Workflow:** [verificarea nativă separată](../.github/workflows/ios.yml) consemnează
  toolchain-ul Apple instalat, construiește motorul nativ, rulează componentele și un
  parcurs UI, apoi compilează o țintă nesemnată pentru dispozitiv. Rezultatul nu califică distribuția.
- **Dependențe native:** proiectul leagă `libjre_emul` și `libiconv`, necesare
  runtime-ului J2ObjC. Vezi [ghidul iOS](../docs/platform/ATF_iOSDelivery.md).

```sh
python3 -B -m unittest discover -s ios/scripts -p 'test_*.py' -v
export J2OBJC_HOME=/absolute/path/to/j2objc/dist
bash ios/scripts/prepare-shared-core.sh "$J2OBJC_HOME"
xcodegen generate --spec ios/project.yml --project ios
IOS_DEVICE=$(python3 ios/scripts/select-simulator.py)
xcodebuild test -project ios/WhistLab.xcodeproj -scheme WhistLab \
  -destination "platform=iOS Simulator,id=$IOS_DEVICE" \
  -parallel-testing-enabled NO -derivedDataPath /absolute/external/build \
  -resultBundlePath /absolute/external/results.xcresult CODE_SIGNING_ALLOWED=NO
```

Pentru joc interactiv pe același Mac local, după build:

```sh
xcrun simctl install "$IOS_DEVICE" /absolute/external/build/Build/Products/Debug-iphonesimulator/WhistLab.app
xcrun simctl launch "$IOS_DEVICE" ro.whistlab.app.ios
open -a Simulator
```

Aplicația compilată include motorul și păstrează checkpoint-ul în simulatorul
respectiv. Jocul nu are nevoie de instrumentele Java, de server de joc sau de conexiune la rețea.

- Build-ul simulatorului nu este un IPA semnat și nu îl instalează pe un iPhone.
- Contractele de adaptare a sintaxei și de selecție a simulatorului rulează pe gazdă
  fără dispozitiv Apple; nu înlocuiesc verificările native ale motorului și interfeței.
- Capturile și aserțiunile sunt păstrate în rezultatul Xcode. Cazurile de componentă
  acoperă confidențialitatea stării publice, comenzi respinse, salvări corupte, persistența
  mâinii cu scor și checkpoint-ul cu 17 cărți în jocul Descrescător în trei.
- Cache-ul compilatorului este specific reviziei sursei, sistemului de operare,
  arhitecturii și Xcode-ului. Simulatorul provine din inventarul instalat, nu dintr-un model presupus.
- J2ObjC 3.1 cere ca expresia switch din constructorul bugetului pentru ruta spre zero
  să fie evaluată printr-o variabilă locală. Pregătirea aplică rescrierea echivalentă
  numai copiei iOS, respinge modificări neașteptate ale sursei și consemnează valorile
  SHA-256 originale/adaptate în `ios/build/java-source-provenance.json`.
- Compilatorul fixat are nevoie și de atribuiri canonice explicite pentru constructorii
  compacți de record revizuiți. Pregătirea păstrează validarea și normalizarea
  parametrilor, adaugă atribuirile echivalente ale câmpurilor și respinge modificarea
  inventarului constructorilor. Fișierele Java comune originale nu sunt rescrise.
- Copia iOS declară și egalitatea după valoare pentru componenta imbricată din
  `PlayedCard`; compilatorul fixat compară altfel componenta `Card` după identitate.
  Aceasta păstrează validarea strictă a istoricului după deserializare, fără să o relaxeze.
- Publicarea prin TestFlight sau App Store necesită arhivare și semnare Apple;
  pașii de distribuție iOS rămân separați de APK-ul Android.
