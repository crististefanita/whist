# Paginarea cititoarelor Whist Web

## Pe scurt

Pachetul compilat Whist Pages a fost verificat în Microsoft Edge 159, pe un profil desktop standard de 1280 × 720, cu zoom și text implicite. Proba a confruntat toate cele 31 de fișiere ale site-ului cu inventarul arhivat.

## Dovezi

| Cititor | Engleză și română |
| --- | --- |
| Reguli de joc | Toate cele 11 secțiuni au apărut în ordine, câte una pe pagină. |
| Realizări | Toate cele 66 de intrări au apărut pe 11 pagini. |

- Butoanele Înapoi, Înainte și Închide au avut etichete și zone de clic distincte.
- Înapoi a fost inactiv pe prima pagină, iar Înainte pe ultima. Revenirea la o pagină a afișat același conținut.
- Închiderea de la pagina 2 a redat meniul principal, iar Joc nou a deschis configurarea. La redeschidere, fiecare cititor a pornit de la prima pagină.

- [Recipisa de calificare](evidence/qualification.json)
- [Adaptoare Web pentru meniu și istoric](../../../docs/platform/ATF_BrowserPresentation.md#adaptoare-comune-pentru-meniu-și-istoric)

<a id="desktop-dismissal"></a>

## Închiderea editorului de nume și a clasamentelor pe desktop

Lansatorul JVM a rulat în Edge la 1920 × 1080, DPR 1 și text la 100%.

| Cititor | Rezultat verificat |
| --- | --- |
| Your name (EN) | Cancel anulează editarea. La redeschidere apare numele inițial. |
| Clasamente (RO) | După Închide, redeschiderea afișează aceleași zece rânduri din răspunsul local. |

Cancel, Închide și Escape au redat focusul controlului care a deschis cititorul. Joc nou a deschis apoi configurarea, iar Înapoi a revenit la meniul principal.

[Recipisa închiderii pe desktop](evidence/desktop-reader-dismissal.json) · [Verificările rămase pe Android compact](../../../docs/feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor)

<a id="android-dismissal-0380"></a>

## Închiderea editorului de nume și a clasamentelor pe Android

APK-ul semnat și Chrome au rulat cu același utilizator temporar pe Android API 28 la 720 × 1280, 360 dpi și font implicit. Chrome a încărcat pachetul Web construit din commitul sursă al APK-ului.

| Acțiune | APK semnat 0.38.0 | Chrome |
|---|---|---|
| Editor de nume EN | Calificat | Calificat |
| Clasamente RO | Calificat | Calificat |

- Close în APK și Cancel în Chrome au abandonat editarea numelui. La redeschidere a apărut valoarea inițială.
- La redeschidere au apărut aceleași 5 rânduri vizibile în APK și aceleași 10 intrări în lista Chrome.
- Joc nou și Înapoi au confirmat că meniul principal a rămas funcțional în ambele limbi și aplicații.
- Chrome a redat focusul comenzii care a deschis fiecare dialog.
- [Recipisa pereche](evidence/signed-0380-android-dismissal.json) leagă 60 de fișiere originale prin SHA-256, inclusiv 16 perechi PNG/XML sincronizate, și consemnează restaurarea profilului Android.
