# Reluarea RAG la recipisa de verificare

## Pe scurt

Dosarul Whist 0.34.0 păstrat furnizează cazul gata de revizie și controlul blocat. Ambele rulează pe aceeași gazdă Windows în jurul publicării recipisei de verificare 03 în jurnalul local.

## Dovezi

- Înainte de publicare, verificarea Java s-a încheiat, iar recipisa temporară a fost sincronizată pe disc. Întreruperea a păstrat 01 și 02. Reluarea le-a reutilizat și a executat verificarea o singură dată.
- După publicarea atomică a recipisei 03, întreruperea a păstrat toate cele trei recipise admise și aceiași octeți ai verdictului. Citirea verdictului sigilat și finalizarea locală au lansat zero etape.
- Verdictele gata de revizie și blocat coincid cu referința deterministă păstrată. Proba păstrează identitățile originale Extent și JUnit și măsoară admiterea intrărilor separat de verificarea Java.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul de execuție și reluare](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
