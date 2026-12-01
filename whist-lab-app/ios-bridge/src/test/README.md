# Testele punții iOS

## Pe scurt

Acest director verifică adaptarea dintre motorul comun și interfața nativă iOS. Testele rulează pe JVM; ele nu califică un build Xcode, randarea simulatorului sau distribuția către dispozitive.

## Contractul verificat

- Proiecția stării publice păstrează ascunse mâinile adversarilor și expune doar acțiunile legale ale jucătorului.
- Traducerea dintre modelele comune și reprezentarea punții păstrează regulile, licitațiile și scorurile.
- Licitațiile respinse păstrează starea activă; un checkpoint invalid elimină sesiunea parțială.
- Recomandarea licitației umane este comparată cu proprietarul Android pentru aceeași sămânță și adversari Normal/Greu; recomandările nu confirmă niciodată o licitație.

[Fixtura comună de recomandare](resources/android-ios-parity.json) furnizează aceleași ID-uri, opțiuni și licitații așteptate componentei JVM și componentei native XCTest. Partea JVM evaluează și proprietarul real al recomandării Android; potrivirea fixturii nu demonstrează singură paritatea vizuală sau funcțională.

## Rulare

Din directorul `whist-lab-app`, executați:

```powershell
./gradlew :ios-bridge:test --no-daemon
```

[Workflow-ul nativ](../../../../.github/workflows/ios.yml) exercită separat motorul tradus, componentele checkpoint-ului local și un parcurs iPhone. Regresia lui nativă păstrează cazul recomandării Android; paritatea funcțională/vizuală completă și distribuția semnată rămân în afara acestei suite a punții.

[Strategia comună de testare](../../../../docs/testing/README.md)
