# Interfața comună pentru jocuri de cărți

## Pe scurt

Whist integrează deja modulul Android comun. Registrul urmărește verificările pe APK și în ceilalți consumatori, limita Unicode a numelui și extinderile care au nevoie de un contract comun. [Contractul bibliotecii](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorități și condiții de închidere

| ID | Ce rămâne | Criteriu de închidere |
|---|---|---|
| UIX01 · UIX02 | Geometria și desenul la consumatori | Pe AAR-ul fixat pentru fiecare joc, compară ancorele, rotunjirile și lizibilitatea la același profil de ecran. Consemnează configurația, regiunea capturată și APK-ul. |
| UIX03 | Tastatura, selecția și focusul pe APK | Confirmați în RO/EN tastarea și lipirea a zece litere non-BMP, refuzul la 11 și păstrarea selecției și a focusului. [Componentele de intrare](../../testing/ATF_Android.md#profil-istoric-clasamente-și-serii) califică regula Whist și intervalele Android simulate. |
| UIX04 | Pozițiile și proiecțiile mesei | Urmează [matricea Android](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii) pentru Whist. Pentru fiecare consumator confruntă ordinea locală a locurilor și o mutare legală aplicată o singură dată. |
| UIX05 | Adoptarea widgeturilor comune de scor și istoric | `score` deține conținutul neutru, randarea Android, coloanele măsurate și panourile sincronizate. Păstrați etichetele Whist și Rentz, premiile și acțiunile rândurilor în adaptoare. Calificați derularea nativă, focusul, reluarea și coloanele specifice în fiecare consumator înainte de închiderea parității. [Contractul widgeturilor](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Costul și acceptanța consumatorilor AAR | Comparați buildul din sursă cu AAR pe aceleași intrări. Rulați probele native pe versiunea admisă și păstrați identitatea ei. [Împachetare și consum](../../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum) |

## Controlul comun „Automat”

- Verificați atingerea și spațiul controlului pe APK compact și cu text mărit în ambele limbi. Refacerea antetului păstrează valoarea furnizată de joc, iar o atingere produce o singură intenție. [Contractul antetului](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)
- Păstrați oprirea controlului activ disponibilă cât un răspuns AI este în așteptare. Un executant controlat livrează răspunsul după oprire; revizia și jurnalul comenzilor trebuie să rămână neschimbate.
- Confruntați bifarea la licitație, oprirea la scor, pauza și reluarea în Whist. Verificați separat poziționarea antetului în consumatorul care folosește AAR-ul. [Acceptanța nativă](ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii)

Pentru fiecare consumator, atașați la UIX06 coordonata AAR și verdictul nativ pentru antet, chenare și notificări. Criteriul de împachetare și calificare a JAR-ului Web aparține [documentației adaptorului](../../../atf-ui-browser/README.md#bibliotecă-pentru-adaptoare).

## Regresie și livrare

Pentru UIX06, păstrează AAR-ul ori JAR-ul exact și manifestul fiecărui consumator. Compară pe aceleași intrări comportamentul variantei construite din sursă cu cel al pachetului. Atașează verdictul nativ al consumatorului. [Contractul de împachetare](../../../whist-lab-app/atf-card-table-ui/README.md) · [Matricea afișajului](../../testing/components/ATF_DisplayComponents.md)

## Acceptanța acțiunilor de rezultat

Tipografia acțiunilor urmează intenția, nu stilul plin sau discret. Responsabilul portabil oferă un rol pentru comenzi și unul secundar; Android și Web aplică scalarea de accesibilitate o singură dată. Titlurile, celulele scorului și zonele de apăsare își păstrează contractele independente.

| Familie | Acțiuni | Mărime logică |
|---|---|---|
| Comandă | Acasă: Joc nou, Reia partida; setări: Începe partida, Înapoi; scor: Mâna următoare, Istoricul scorului, Meniul principal | 16 |
| Secundar | Acasă: Clasamente, Realizări, Reguli; scor: Calculul punctajului | 14 |

- Componentele trebuie să compare aceleași roluri semantice în meniul principal, setări și scor, să păstreze callback-urile și să respingă scalarea veche sau dublată în RO/EN și cu text mărit. Etichetele secundare pot fi mai mici; zona lor de apăsare rămâne de cel puțin 48 de unități logice.
- Acceptanța raster nativă trebuie să observe suplimentar etichetele complete, încadrarea verticală și ultima acțiune pe APK-uri Whist și Rentz identificate. Rolurile comune sau măsurătorile DOM controlate nu certifică singure lipsa tăierii pe Android. Păstrați UI-02 deschis până la observarea acestei granițe.

## Acceptanța prezentării comune

<a id="ui-three-module-plan"></a>

[Arhitectura și matricea executabilă](../../testing/ATF_TestingGuide.md) definesc separarea celor trei module. UI-04 s-a închis pe APK-ul semnat Whist 0.30.0. Proba păstrată a respins callback-ul vechi și a pornit o singură colectare pe tabla curentă. [Recipisa nativă originală](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/diagnostics/controlled-android/index.json) · [Componenta primei desenări](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java)

<details>
<summary><strong>Controale de test pentru prima desenare</strong></summary>

```yaml
testChanges:
  - id: UI04-FIRST-DRAW-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: UI04-FIRST-DRAW-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

</details>
