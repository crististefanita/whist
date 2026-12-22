# Cercetarea și calificarea jucătorilor

## Pe scurt

Responsabilul politicilor Whist deține aceste criterii de cercetare și calificare. Regulile deja implementate sunt descrise în [modelul deciziei](../ai/ATF_DecisionModel.md), iar promovarea urmează [protocolul offline](../learning/README.md).

## Lacune și limite de calificare

| Prioritate | Subiect | Stare și criteriu de închidere |
|---|---|---|
| P1 | Inferența cărților la 2–8 cărți | Califică inferența comună mai bogată despre comportamentul adversarilor folosind tipare identificate, suport legal, regularizare și loturi independente. Configurația regulilor descrie ponderile limitate ale licitațiilor publice deja folosite. [Inferența comportamentului](../ai/ATF_RulesConfiguration.md#inferența-comportamentului) |
| P1 | Interpretarea probabilităților | Calibrează pe jocuri înregistrate independent și extinde probele de dezvoltare la cinci–opt cărți și la politicile adverse rămase. [Admiterea eșantioanelor](../ai/ATF_DecisionModel.md#reproductibilitate-și-limite) · [Calibrarea la o carte pe trei politici simulate](../../release/hard-one-card-calibration/README.md) · [Calibrarea la două cărți](../../release/hard-two-card-calibration/README.md) · [Calibrarea la trei cărți](../../release/hard-three-card-calibration/README.md) · [Calibrarea la patru cărți pe simulări păstrate](../../release/hard-four-card-calibration/README.md) |
| P1 | Cost pe dispozitivul țintă | Măsoară latența și consumul pe un profil Android identificat. [Măsurători și bugete JVM](../ai/ATF_CostQualification.md) |
| P1 | Forță strategică | Confirmă forța strategică pe distribuții rezervate admise și politici adverse reprezentative, cu rezultate pe loc și rol. [Evaluare offline](../learning/README.md#interpretare) |

## Reutilizarea mecanismelor

[Contractele adaptoarelor și criteriile de transfer](../learning/ATF_GameTransfer.md#contractele-adaptorului)

| Prioritate | Responsabil și frontieră | Criteriu de închidere |
|---|---|---|
| P2 | Laborator: identitatea sursei și admiterea evaluării combină contracte reutilizabile cu namespace-ul jocului. | Un al doilea adaptor păstrează proveniența, refuzul suprapunerii și recuperarea; migrarea registrului nu resetează expunerea și nu schimbă identitățile vechi implicit. |
| P2 | Motor și laborator: comparația politicilor depinde de scorul și observația Whist. | Un contract comun separă observația, acțiunea, metrica și oracolul; două adaptoare reale demonstrează paritatea și păstrează acțiunile independente de datele ascunse. |
