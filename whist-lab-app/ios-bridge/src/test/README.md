# Testele punții iOS

## Pe scurt

Acest director verifică adaptarea de referință dintre motorul comun și puntea sa Java–nativ. Testele rulează pe JVM; ele nu califică build-ul Xcode, simulatorul sau distribuția către dispozitive.

## Contractul verificat

- Proiecția stării publice păstrează ascunse mâinile adversarilor și expune doar acțiunile legale ale jucătorului.
- Traducerea dintre modelele comune și reprezentarea punții păstrează regulile, licitațiile și scorurile.
- Licitațiile refuzate păstrează starea activă; un checkpoint invalid șterge sesiunea parțială.
- Recomandarea licitației umane este comparată cu responsabilul Android pentru aceeași sămânță și adversari Normal/Hard; recomandările nu depun niciodată contractul.

[Fixture-ul comun de recomandare](resources/android-ios-parity.json) furnizează aceleași ID-uri, setări și licitații așteptate componentei JVM și componentei native XCTest. Checkpoint-urile pentru interacțiunea montată sunt rejucate și prin motorul JVM original, cu așteptări de scor verificate independent. Partea JVM evaluează responsabilul Android real; potrivirea fixture-ului singură nu demonstrează paritatea afișajului sau a funcțiilor.

## Rulare

Din directorul `whist-lab-app`, executați:

```powershell
./gradlew :ios-bridge:test --no-daemon
```

[Workflow-ul nativ](../../../../.github/workflows/ios.yml) exercită separat motorul de referință tradus, interfața inclusă într-un Worker WebKit real și un parcurs iPhone scurt. Regresia nativă păstrează fixture-ul Android de recomandare; paritatea completă de funcții/afișaj și distribuția semnată rămân în afara suitei punții.

[Strategia comună de testare](../../../../docs/testing/README.md)
