# Dovezi Android end-to-end

Cele șapte fluxuri obligatorii nu au fost rerulate în această iterație RAG. SHA-256-ul APK-ului semnat este identic octet cu octet cu cel al candidatului, iar receipt-urile păstrează instantaneul sursei originale, profilul dispozitivului și rezultatul. Admiterea RAG actuală verifică delta sursei și permite reutilizarea numai fiindcă schimbările se limitează la verificarea livrării și orchestrarea testelor.

## Identitatea candidatului

- SHA-256 APK candidat: `ba4fad67af1fcd9758fffdd67bddad0ef5113120ed9c571bab636d2d876cb692`
- Commitul sursei candidate: `6f36b0d6785acde9611209a8f1a09eee5879aa9f`
- Android API: 28
- Profil de afișare: 1080×1920 la 440 dpi
- Schema dovezilor: capturi Extent inline Base64; nu există fișiere separate de imagine.

## Fluxuri

- [history-release-sanity — raport](./history-release-sanity/report.html) · [receipt-ul execuției](./history-release-sanity/execution.json) · dovada sursei originale: [history-release-sanity/source-provenance.json](./history-release-sanity/source-provenance.json)
- [responsive-ui-sanity — raport](./responsive-ui-sanity/report.html) · [receipt-ul execuției](./responsive-ui-sanity/execution.json) · dovada sursei originale: [responsive-ui-sanity/source-provenance.json](./responsive-ui-sanity/source-provenance.json)
- [signed-release-achievements — raport](./signed-release-achievements/report.html) · [receipt-ul execuției](./signed-release-achievements/execution.json) · dovada sursei originale: [signed-release-achievements/source-provenance.json](./signed-release-achievements/source-provenance.json)
- [signed-release-auto-game — raport](./signed-release-auto-game/report.html) · [receipt-ul execuției](./signed-release-auto-game/execution.json) · dovada sursei originale: [signed-release-auto-game/source-provenance.json](./signed-release-auto-game/source-provenance.json)
- [signed-release-bidding — raport](./signed-release-bidding/report.html) · [receipt-ul execuției](./signed-release-bidding/execution.json) · dovada sursei originale: [signed-release-bidding/source-provenance.json](./signed-release-bidding/source-provenance.json)
- [signed-release-home-profile — raport](./signed-release-home-profile/report.html) · [receipt-ul execuției](./signed-release-home-profile/execution.json) · dovada sursei originale: [signed-release-home-profile/source-provenance.json](./signed-release-home-profile/source-provenance.json)
- [signed-release-smoke — raport](./signed-release-smoke/report.html) · [receipt-ul execuției](./signed-release-smoke/execution.json) · dovada sursei originale: [signed-release-smoke/source-provenance.json](./signed-release-smoke/source-provenance.json)
