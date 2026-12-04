# Cercetarea și calificarea jucătorilor

## Pe scurt

Responsabilul politicilor Whist deține aceste criterii de cercetare și calificare. Regulile deja implementate sunt descrise în [modelul deciziei](../ai/ATF_DecisionModel.md), iar promovarea urmează [protocolul offline](../learning/README.md).

## Lacune și limite de calificare

| Prioritate | Subiect | Stare și criteriu de închidere |
|---|---|---|
| P1 | Inferența cărților la 2–8 cărți | Ponderarea generală după comportamentul fiecărui adversar rămâne experimentală. Activarea cere model identificat, suport legal, regularizare și progres separat pe loturi noi. Modelul activ de o carte are domeniu separat. |
| P1 | Interpretarea probabilităților | Calificați distribuția de propunere, bugetul, incertitudinea și calibrarea pe date noi înainte de a interpreta o frecvență de model ca probabilitate a lumii ascunse. [Contractul de admitere a eșantioanelor](../ai/ATF_DecisionModel.md#reproductibilitate-și-limite) și oracolele didactice finite nu stabilesc un posterior calibrat. |
| P1 | Cost pe mediul țintă și progres strategic | [Calificarea JVM](../ai/ATF_CostQualification.md) deține componentele, bugetele și măsurarea pe poziții generate la 2–8 cărți. Latența și consumul pe dispozitiv cer profil Android identificat; progresul strategic cere evaluare separată pe rol, adversar și loc, cu surse înghețate. Niciunul nu se deduce din costul JVM. |

## Coordonarea evaluării și delimitarea mecanismelor

| Prioritate | Lacună demonstrabilă în sursă | Criteriu de închidere |
|---|---|---|
| P2 | Selecția generică de focus după categorii nu are un consumator calificat în sursele curente. | Selector cu manifest părinte, subset și hash-uri verificate, criterii de acoperire și refuzul loturilor rezervate; până atunci rămâne propunere. |

Contractele implementate sunt explicate în [modelul deciziei](../ai/ATF_DecisionModel.md), [colecții](../testing/execution/ATF_Collections.md) și [selecția pentru învățare](../learning/ATF_Selection.md). Aceste criterii rămân deschise până la verificarea mecanismului cerut.

[Registrul comun de expunere](../learning/ATF_EvaluationRegistry.md) deține rezervarea și refuzul suprapunerilor între corpusuri. Implementarea registrului și criteriul de progres strategic sunt contracte distincte; disponibilitatea unui lot nu demonstrează superioritatea politicii.

## Verificarea autonomă a laboratorului

[Contractul corpusului](../learning/ATF_Corpus.md) deține fixture-urile legale generate, publicarea atomică și recuperarea după oprire forțată.

[Calificarea sarcinii declarate](../learning/ATF_Corpus.md#calificarea-sarcinii-declarate) leagă validarea completă, selecția, copierea, publicarea și recuperarea după oprire forțată de aceeași sarcină versionată și de limitele ei de resurse. O altă dimensiune a arhivei sau un alt profil semantic cere propria calificare; contractul nu extrapolează costul ori puterea strategică.

## Reutilizarea mecanismelor

[Contractul transferului](../learning/ATF_GameTransfer.md) deține inventarul reutilizabil, lecțiile și admiterea unui domeniu nou. Extragerea unor mecanisme suplimentare rămâne condiționată de un consumator și de contracte independente; pregătirea metodei nu califică automat un al doilea joc.

| Prioritate | Responsabil și frontieră | Criteriu de închidere |
|---|---|---|
| P2 | Laborator: identitatea sursei și admiterea evaluării combină contracte reutilizabile cu namespace-ul jocului. | Un al doilea adaptor păstrează proveniența, refuzul suprapunerii și recuperarea; migrarea registrului nu resetează expunerea și nu schimbă identitățile vechi implicit. |
| P2 | Motor și laborator: comparația politicilor depinde de scorul și observația Whist. | Un contract comun separă observația, acțiunea, metrica și oracolul; două adaptoare reale demonstrează paritatea și păstrează acțiunile independente de datele ascunse. |
| P2 | Testare produs nou: mock-ul poate conserva o ipoteză greșită despre cerință. | Registru cu stări confirmat/observat/presupus, controale negative și confruntare minimă cu sistemul real; o observație neconfirmată nu devine etichetă de succes. |

## Joc la 0

| Prioritate | Risc | Criteriu de închidere |
|---|---|---|
| P2 | Ponderile abstracte pot favoriza o cale aritmetică greu de jucat. Un exemplu de componentă nu stabilește frecvența conversiei la 500 ori costul căutării. | Comparați partide noi pereche, cu ambele programe, 3–6 locuri și serii pornite/oprite. Măsurați conversiile la 500, schimbările de țintă, locurile în clasament și latența căutării per loc înainte de a declara progres strategic. Echilibrați ordinea brațelor și încălziți JVM-ul în afara lotului măsurat înainte de a trage concluzii comparative despre latență. |
| P2 | Ratele dintr-un prefix advers controlat supraestimează cât de frecvent apare ocazia în jocul liber. Eșantionarea poate lăsa fără sprijin o cale aritmetic posibilă. | Raportați lotul natural separat de lotul controlat, cu numitor, faza primei alegeri și conversii pentru fiecare nivel. Păstrați loturi mai mari cu rotații de dificultate și măsurați costul pentru mâinile în care se evaluează mai multe ținte. |

- Folosește [componenta de partide pereche](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPairedMatchTest.java), [activarea](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPolicyComponentTest.java) și [controalele de limite/serii](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchBoundsComponentTest.java) ca regresii locale; ele nu stabilesc ratele naturale de conversie.
- [Contractul deciziei](../ai/ATF_DecisionModel.md#când-ai-ul-joacă-la-0) deține comportamentul politicii. Păstrează observațiile și timpii specifici lotului în auditul extern.

## Evoluția motorului

| Prioritate | Responsabil și lucrare | Criteriu de închidere |
|---|---|---|
| P2 | Motorul: calificarea frontierelor prin mutanți semantici. | Inversarea obligației de atu, a câștigătorului sau a întreruperii seriei este detectată independent; acoperirea JaCoCo se interpretează separat de corectitudine. |

## Contractele calificării

Lucrările deschise de mai sus se verifică prin contractele responsabile; o schimbare de documentație nu califică politica.

| Criteriu obligatoriu | Contract și frontieră |
|---|---|
| Informație și model | [Inferența comportamentului](../ai/ATF_RulesConfiguration.md#inferența-comportamentului): reconstrucție fără dublare, fără viitor, cărți neîmpărțite posibile și suport fără observații, constant sau concentrat. Factorii individuali nu certifică distribuția comună a adversarilor. |
| Independența mecanismelor | [Modelul deciziei](../ai/ATF_DecisionModel.md): separați restricția legală, plauzibilitatea voluntară, continuarea și utilitatea; o probă a helperului rămâne limitată la acel API. |
| Garanție și rezervă | [Componentele AI](../testing/components/ATF_AiComponents.md): observație permisă, cuantificatori independenți și comportament explicit în afara domeniului ori la buget epuizat. |
| Promovare și date | [Protocolul offline](../learning/README.md#ciclul-de-îmbunătățire): înghețare, separarea ajustării de evaluare și toate criteriile declarate; rezultate și decizie păstrate extern. |

Catalogul de onoruri și calibrarea descriptivă au [unități și precondiții proprii](../ai/ATF_HandPatternsRo.md). Coerența lor documentară și medierea grupurilor nu închid criteriul probabilităților calibrate sau progresul strategic.

[Reguli și ponderi](../ai/ATF_RulesConfiguration.md) · [Testarea componentelor AI](../testing/components/ATF_AiComponents.md) · [Rutarea responsabilităților](README.md)

## Control menținut pentru sarcina corpusului

<details>
<summary><strong>Control de regresie legat de sursă — declarație tehnică</strong></summary>

```yaml
testChanges:
  - id: LAB-02-CORPUS-WORKLOAD
    status: ACTIVE
    base: 3a2e79a0b7ffce267c5d36cc3d200322192a9645
    expires: 2026-12-27
    reason: >-
      The versioned workload fixes distinct legal traces, seat and series diversity, selection cap and resource limits before execution. The same immutable archive qualifies complete curation and exact-claim recovery; original source and publication hashes, inventory and recovered selection remain independent comparisons. Timings and peak RSS are bounded observations for that workload, without claims about other archive sizes or playing strength.
    proof: "mvn -o -pl atf-tests -am -Dtest=CorpusPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#declaredDistinctWorkloadQualifiesPublicationAndRecoveryWithinOneBudget
      negative:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals
    paths:
      - 'atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java'
      - 'whist-lab-app/ai-lab/tools/qualification/active-corpus-hard-stop-child.mjs'
      - 'whist-lab-app/ai-lab/tools/qualification/corpus-workload-profile.json'
      - 'whist-lab-app/ai-lab/tools/testing/corpus-workload.test.mjs'
```

</details>
