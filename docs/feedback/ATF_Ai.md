# Cercetarea și calificarea jucătorilor

## Pe scurt

Responsabilul politicilor Whist deține aceste criterii de cercetare și calificare. Regulile deja implementate sunt descrise în [modelul deciziei](../ai/ATF_DecisionModel.md), iar promovarea urmează [protocolul offline](../learning/README.md).

## Lacune și limite de calificare

| Prioritate | Subiect | Stare și criteriu de închidere |
|---|---|---|
| P1 | Inferența cărților la 2–8 cărți | Ponderarea generală după comportamentul fiecărui adversar rămâne experimentală. Activarea cere model identificat, suport legal, regularizare și progres separat pe loturi noi. Modelul activ de o carte are domeniu separat. [Inferența comportamentului](../ai/ATF_RulesConfiguration.md#inferența-comportamentului) |
| P1 | Interpretarea probabilităților | Calificați distribuția de propunere, bugetul, incertitudinea și calibrarea pe date noi înainte de a interpreta o frecvență de model ca probabilitate a lumii ascunse. [Contractul de admitere a eșantioanelor](../ai/ATF_DecisionModel.md#reproductibilitate-și-limite) și oracolele didactice finite nu stabilesc un posterior calibrat. |
| P1 | Cost pe mediul țintă și progres strategic | [Calificarea JVM](../ai/ATF_CostQualification.md) deține componentele, bugetele și măsurarea pe poziții generate la 2–8 cărți. Latența și consumul pe dispozitiv cer profil Android identificat; progresul strategic cere evaluare separată pe rol, adversar și loc, cu surse înghețate. Niciunul nu se deduce din costul JVM. |

## Coordonarea evaluării și delimitarea mecanismelor

| Prioritate | Lacună demonstrabilă în sursă | Criteriu de închidere |
|---|---|---|
| P2 | Selecția generică de focus după categorii nu are un consumator calificat în sursele curente. | Selector cu manifest părinte, subset și hash-uri verificate, criterii de acoperire și refuzul loturilor rezervate; până atunci rămâne propunere. |

[Contractul de selecție](../learning/ATF_Selection.md) · [Registrul de expunere pentru evaluare](../learning/ATF_EvaluationRegistry.md#integrarea-și-verificarea)

## Reutilizarea mecanismelor

[Contractele adaptoarelor și criteriile de transfer](../learning/ATF_GameTransfer.md#contractele-adaptorului)

| Prioritate | Responsabil și frontieră | Criteriu de închidere |
|---|---|---|
| P2 | Laborator: identitatea sursei și admiterea evaluării combină contracte reutilizabile cu namespace-ul jocului. | Un al doilea adaptor păstrează proveniența, refuzul suprapunerii și recuperarea; migrarea registrului nu resetează expunerea și nu schimbă identitățile vechi implicit. |
| P2 | Motor și laborator: comparația politicilor depinde de scorul și observația Whist. | Un contract comun separă observația, acțiunea, metrica și oracolul; două adaptoare reale demonstrează paritatea și păstrează acțiunile independente de datele ascunse. |
| P2 | Testare produs nou: mock-ul poate conserva o ipoteză greșită despre cerință. | Registru cu stări confirmat/observat/presupus, controale negative și confruntare minimă cu sistemul real; o observație neconfirmată nu devine etichetă de succes. |

## Evoluția motorului

| Prioritate | Responsabil și lucrare | Criteriu de închidere |
|---|---|---|
| P2 | Motorul: calificarea frontierelor prin mutanți semantici. | Inversarea obligației de atu, a câștigătorului sau a întreruperii seriei este detectată independent; acoperirea JaCoCo se interpretează separat de corectitudine. |
