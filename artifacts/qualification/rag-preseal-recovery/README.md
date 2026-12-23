# Recuperarea RAG înainte de recipisa de evaluare

## Pe scurt

Proba Windows întrerupe coordonatorul LangGraph după scrierea verdictului și înainte de publicarea recipisei 02. Exercită intrări gata de revizie și blocate.

## Dovezi de recuperare

Coordonatorul reutilizează recipisa etapei 01, păstrează octeții verdictului neadmis și repetă evaluarea o singură dată. Redeschiderea după finalizare întoarce verdictul sigilat fără să lanseze noduri ale grafului sau comenzi de etapă. Recipisa leagă identitățile Extent și JUnit originale și consemnează timpii de admitere și evaluare.

- [Recipisa de recuperare](evidence/qualification.json)
- [Contractul execuției și reluării](../../../docs/testing/execution/ATF_QualificationExecution.md)
