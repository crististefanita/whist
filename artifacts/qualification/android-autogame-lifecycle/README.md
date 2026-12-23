# AutoGame în timpul unei mâini pe Android

## Pe scurt

APK-ul Whist de depanare, semnat, a fost verificat pe Android API 28 cu scara implicită a textului, în engleză și română. Ambele scenarii de Whist românesc la patru locuri au reluat din meniul aplicației o poziție salvată. Probele au folosit motorul jocului, comenzile și checkpointurile reale.

## Dovezi

| Fază | Rezultat observat în engleză și română |
| --- | --- |
| Licitare și joc | Controlul a pornit debifat, a acceptat activarea și a rămas bifat în joc, iar motorul a înregistrat patru licitații legale. |
| Pauză și reluare | Cât meniul de joc a rămas deschis, poziția ultimei cărți s-a păstrat cel puțin 2,45 secunde, cu AutoGame activ. La închiderea meniului cu Înapoi, motorul a jucat cartea rămasă a locului 0 fără o nouă bifare. |
| Scor și mâna următoare | Bifa a dispărut la scor. Continuarea a deschis mâna a doua la licitare manuală. |
| Joacă din nou | Scorul final a oferit comanda Joacă din nou, care a deschis o partidă nouă la prima mână cu licitare manuală. |

Prima captură în engleză a mâinii următoare a prins înlocuirea layoutului. Verificarea imediat următoare a confirmat bifa debifată. Captura inițială rămâne în diagnostic.

- [Recipisa de calificare](evidence/qualification.json)
- [Acceptanța Android punctuală](../../../docs/testing/ATF_Android.md#acceptanță-android-punctuală)
