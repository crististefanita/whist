# Calificarea Android pentru AND-02

## Pe scurt

Observațiile pe Android API 28 identifică APK-ul semnat Whist Lab 0.34.0. AND-02 rămâne deschis până la verificările rămase pe profilul înalt și la calificarea matricei AutoGame pe profilul compact.

## Observații native

| Verificare | Profil | Rezultat | Dovezi |
|---|---|---|---|
| Levată manuală la cinci locuri | 1080×2448 px, 440 dpi, EN, text la 130% | Levata completă a afișat cinci fețe distincte, fără insignă de tură. În capturile de joc, insigna a trecut de la You la Mara, Dora și Luca. Pe ecranul de scor nu a apărut o insignă. | [PNG levată completă](evidence/tall-5-en/005.png) · [PNG scor](evidence/tall-5-en/007.png) · [Cronologia capturilor](evidence/tall-5-en/timeline.tsv) |
| Joc manual la trei locuri | 1080×2448 px, 440 dpi, EN, text la 130% | Ierarhia a indicat pe rând You, Dinu și Toma la locuri fixe. La o schimbare de tură, PNG-ul arăta încă insigna lui You, iar ierarhia îl indica pe Dinu. Levata completă a afișat trei fețe, iar scorul nu avea insignă. | [PNG la schimbarea turei](evidence/tall-3-en/002.png) · [Ierarhie la schimbarea turei](evidence/tall-3-en/002.xml) · [PNG levată completă](evidence/tall-3-en/004.png) |
| Comenzile AutoGame la trei locuri | 720×1280 px, 360 dpi, EN, text la 130% | Ierarhia capturată îl indica pe You ca actor în AutoGame, cu toate cărțile manuale dezactivate. Scorul nu avea insignă, iar licitarea manuală a revenit la mâna următoare. PNG-ul a decupat mâna privată, iar acceptanța vizuală completă rămâne deschisă. | [Ierarhie AutoGame activ](evidence/compact-3-en/004.xml) · [Ierarhie scor](evidence/compact-3-en/auto-score.xml) · [Revenirea la licitare](evidence/compact-3-en/returned-manual-bid.xml) |
| Poziția celor cinci locuri la licitare și joc | 720×1280 px, 360 dpi, RO, text la 130% | Toate cele cinci chenare s-au deplasat cu 216 px în sus. Lățimea, înălțimea și poziția orizontală au rămas constante. Prima carte disponibilă pentru joc manual a rămas vizibilă integral la 142×261 px. | [PNG licitare](evidence/compact-5-ro/manual-bid.png) · [Ierarhie licitare](evidence/compact-5-ro/manual-bid.xml) · [PNG joc](evidence/compact-5-ro/manual-play.png) · [Ierarhie joc](evidence/compact-5-ro/manual-play.xml) |

## Rularea Maven de referință

Classpath-ul Maven offline a citit direct 26 de JAR-uri terțe din cache-ul comun și a scris zero copii private. Amprenta cache-ului a rămas aceeași.

Interfața sistemului Android a încetat să răspundă în timpul testului AutoGame selectat la patru locuri. Testul a înregistrat o eroare și nu a stabilit verdictul pentru comportamentul aplicației.

## Dovezi păstrate

[Recipisa tehnică](receipt.json) identifică APK-ul, fișierele originale selectate și valorile lor SHA-256. Încercările complete se află în arhiva externă a rulării.

- Capturile pe profilul înalt păstrează ierarhia dinainte și de după fiecare PNG.
- Capturile compacte păstrează rasterul fizic de 1080×1920 px. Măsurătorile locurilor și cărții folosesc coordonatele ierarhiei de 720×1280 px.
