# Ultima levată și istoricul ajustat pe APK și Chrome

## Pe scurt

APK-ul de depanare semnat și Chrome 101 au primit aceiași octeți pentru fiecare dintre cele două checkpointuri de Whist românesc 1–8–1, cu patru locuri. Ambele aplicații au rulat pe același emulator Android API 28, în portret standard, la scara implicită a textului și cu animațiile sistemului activate. Fiecare checkpoint a fost verificat în română și engleză.

## Dovezi

| Checkpoint | Rezultat observat în ambele aplicații |
| --- | --- |
| Mâna 24, înaintea ultimei cărți | Jucătorul a depus asul de treflă, completând levata de patru cărți în ordinea așteptată. Cărțile s-au strâns spre locul 0 înainte de apariția scorului. Câștigătorul, ultima levată, identitatea partidei și soldurile după toate cele 24 de mâini au coincis cu reperul păstrat. |
| Mâna 9, istoricul ajustat | Cele patru celule `P` au afișat −14, 62, 60 și 60. Penalizarea de −5 și cele trei bonusuri de +10 au apărut numai în celulele lor. Rândurile vecine au rămas fără marcaje. Ambele aplicații au afișat aceleași valori și marcaje după redeschidere. |

- Salvarea finală din APK a coincis octet cu octet cu reperul nativ. Chrome a păstrat câmpurile verificate ale partidei și scorului într-o salvare cu alt hash.
- Android a adăugat câmpul implicit de eligibilitate pentru clasament la încărcarea istoricului ajustat. Istoricul a păstrat starea salvată și celulele vizibile după redeschidere.

- [Recipisa de calificare](evidence/qualification.json)
- [Procedura pentru comparația APK și Chrome](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)
- [Contractul istoricului de scor](../../../docs/game/ATF_ScoreHistory.md)
