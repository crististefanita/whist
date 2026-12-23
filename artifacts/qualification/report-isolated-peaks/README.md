# Randarea și navigarea izolate în Extent

## Pe scurt

Aceeași intrare fixă rulează în JVM-uri noi, cu o singură publicare finală sau cu trei scrieri integrale intermediare înaintea aceleiași publicări. Un proces Chromium nou, fără rețea, deschide HTML-ul autonom și navighează separat.

## Dovezi

Proba include 12 invocări și 2.304 valori integrale a câte 4.096 de caractere. Verificarea de după navigare controlează toate cele 12 comparații, inclusiv o neconcordanță deliberată, și valorile integrale.

Fiecare variantă a rulat de 3 ori. Valorile sunt medianele vârfurilor eșantionate. Proba Chromium măsoară arborele dedicat, de la fila goală până la încărcarea fișierului local și deschiderea a trei fișe de invocare.

| Măsurătoare | Doar publicarea finală | Trei scrieri intermediare și publicarea finală |
|---|---:|---:|
| Heap JVM utilizat | 957,5 MiB | 204,1 MiB |
| Memorie rezidentă a procesului JVM | 1.032,2 MiB | 319,4 MiB |
| Memorie rezidentă în arborele Chromium | 389,1 MiB | 391,7 MiB |
| HTML intermediar scris per rulare | 0 MB | 18,52 MB |

Ambele variante au păstrat aceiași proprietari, aceleași verdicte și aceleași valori integrale fără rețea. Publicarea doar la final evită trei scrieri integrale intermediare și are un vârf de memorie la publicare mai mare în acest profil.

Intervalele de memorie rezidentă ale browserului se suprapun. Cel mai mare interval între eșantioanele Windows a fost de 1,116 s.

Cele două profiluri Gradle din producție au măsurători separate. [Calificarea rapoartelor de producție](../report-production-peaks/README.md)

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul de resurse pentru raportare](../../../docs/testing/reporting/ATF_Presentation.md#consumer-resource-envelope)
