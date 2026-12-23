# Colectarea levatei la trei până la șase locuri pe Android

## Pe scurt

APK-ul de depanare semnat a trecut opt cazuri pe emulatorul Android API 28, în portret standard, cu scara implicită a textului și animațiile sistemului activate. La fiecare configurație, de la trei la șase locuri, proba a folosit o mână validă de o singură carte pe ecranul real al partidei. Jucătorul uman a pus ultima carte o dată cu colectare normală și o dată cu anulare explicită în timpul mișcării.

## Dovezi

- Colectarea normală s-a încheiat înainte de afișarea scorului final la fiecare configurație.
- Anularea a restabilit transformările și starea decupării la fiecare configurație. Apelurile ulterioare ale animației au păstrat starea restabilită.
- Cele 19 cadre eșantionate cuprind 87 de fețe de cărți. Zona vizibilă a fiecărei cărți a rămas în limitele mesei în cadrele eșantionate. Cele 20 de capturi PNG realizate pe ecranul aplicației surprind mișcarea, starea restabilită sau scorul.

- [Recipisa de calificare](evidence/qualification.json)
- [Acceptanța Android punctuală](../../../docs/testing/ATF_Android.md#focused-android-acceptance)
