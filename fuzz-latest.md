# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1335 s (Startwert-Basis 20797 = 2026-12-10). 6 (0.0 %) mit harten Befunden, 75828 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 8 | Startwert 20797083240: Woche ab 2027-03-01: Frische bis -63 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42599 | 42.6 % | 119377 | Startwert 20797063593: Woche ab 2026-11-02: Frische bis -39 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27378 | 27.4 % | 104357 | Startwert 20797063253: Woche ab 2026-11-16: geplant 240 TSS, 1.8-mal so viel wie zuletzt gefahren (136/Woche, beste Woche 196) |
| # × … – eintönig | 24921 | 24.9 % | 106985 | Startwert 20797062489: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20604 | 20.6 % | 22375 | Startwert 20797062772: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4208 | 4.2 % | 25462 | Startwert 20797064139: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3976 | 4.0 % | 3976 | Startwert 20797064323: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3022 | 3.0 % | 3022 | Startwert 20797063577: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2854 | 2.9 % | 5353 | Startwert 20797065932: Woche ab 2026-11-16: Fitness steigt um 8.0 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2605 | 2.6 % | 2605 | Startwert 20797063174: Event-Tag: Frische -11 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2564 | 2.6 % | 2564 | Startwert 20797064732: Event-Tag: Frische -11 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2334 | 2.3 % | 2334 | Startwert 20797072403: Woche ab 2026-12-07: nach 9 Tagen Krankheit 160 min geplant, mehr als davor (141) |
| Erholungswoche direkt vor dem Tapering | 665 | 0.7 % | 665 | Startwert 20797065680: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 470 | 0.5 % | 470 | Startwert 20797077541: Event-Tag: Frische -12 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 133 | 0.1 % | 133 | Startwert 20797116204: Woche ab 2026-12-14: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20797083240: PERFORMANCE, GRAVEL GOOD_TIME 125 km/1625 hm in 19 Wochen, Zeit Mo–So [3.0, 2.0, 3.5, 1.75, 3.25, 7.25, 7.25] (28.0 h), Ausfälle 13 %, fährt 99 % der Dauer, pendelt 50 min, Rennen Woche 14, krank Woche 9 (19 Tage) [#20797083240]
- **Frische bis # TSB gefallen** – Startwert 20797063593: HOBBY, BIKEPACKING COMPETE 703 km/2109 hm in 2 Wochen, Zeit Mo–So [2.0, 1.5, 2.0, 1.75, 1.75, 4.75, 4.0] (17.8 h), Ausfälle 7 %, fährt 124 % der Dauer [#20797063593]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20797063253: HOBBY, GRAVEL GOOD_TIME 134 km/1340 hm in 3 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 0.5, 0.5, 2.5, 2.75] (7.5 h), Ausfälle 7 %, fährt 95 % der Dauer, Rennen Woche 3, Reisewoche 2 [#20797063253]
- **# × … – eintönig** – Startwert 20797062489: AMBITIOUS, TIME_TRIAL GOOD_TIME 42 km/126 hm in 2 Wochen, Zeit Mo–So [2.25, 2.5, 2.25, 1.0, 1.5, 3.25, 5.75] (18.5 h), Ausfälle 6 %, fährt 77 % der Dauer [#20797062489]
- **# Belastungswochen am Stück** – Startwert 20797062772: AMBITIOUS, BIKEPACKING FINISH 468 km/3276 hm in 6 Wochen, Zeit Mo–So [1.25, 1.25, 0.0, 0.0, 0.0, 0.0, 2.0] (4.5 h), Ausfälle 25 %, fährt 105 % der Dauer [#20797062772]
- **harte Einheit am Tag nach # min geplant** – Startwert 20797064139: BEGINNER, ULTRA GOOD_TIME 1213 km/31538 hm in 2 Wochen, Zeit Mo–So [1.0, 0.5, 0.75, 0.25, 0.75, 2.0, 3.0] (8.3 h), Ausfälle 15 %, unter der Woche +57 %, fährt 84 % der Dauer, pendelt 20 min [#20797064139]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20797064323: BEGINNER, BIKEPACKING GOOD_TIME 1131 km/15834 hm in 5 Wochen, Zeit Mo–So [1.25, 1.25, 1.0, 0.5, 1.5, 1.75, 1.5] (8.8 h), Ausfälle 24 %, fährt 96 % der Dauer, Rennen Woche 2 [#20797064323]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20797063577: HOBBY, GRAN_FONDO COMPETE 96 km/1440 hm in 5 Wochen, Zeit Mo–So [1.0, 2.25, 0.75, 2.25, 1.0, 2.25, 2.0] (11.5 h), Ausfälle 15 %, fährt 102 % der Dauer, pendelt 30 min, Urlaub Woche 2 (1 Wo.) [#20797063577]
- **Fitness steigt um # CTL** – Startwert 20797065932: HOBBY, GRAVEL COMPETE 242 km/6050 hm in 4 Wochen, Zeit Mo–So [1.75, 1.5, 2.0, 1.75, 1.0, 4.0, 4.0] (16.0 h), Ausfälle 0 %, unter der Woche +34 %, fährt 102 % der Dauer, pendelt 90 min [#20797065932]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20797063174: HOBBY, CRITERIUM GOOD_TIME 67 km/469 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.5, 0.0, 1.25, 2.25, 0.0] (5.0 h), Ausfälle 6 %, fährt 81 % der Dauer, pendelt 90 min [#20797063174]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20797064732: BEGINNER, BIKEPACKING COMPETE 417 km/5004 hm in 2 Wochen, Zeit Mo–So [1.25, 1.5, 1.25, 1.25, 1.0, 3.0, 2.25] (11.5 h), Ausfälle 2 %, fährt 83 % der Dauer, pendelt 70 min [#20797064732]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20797072403: HOBBY, BIKEPACKING GOOD_TIME 1534 km/13806 hm in 5 Wochen, Zeit Mo–So [1.25, 1.0, 0.75, 0.75, 1.25, 0.0, 0.0] (5.0 h), Ausfälle 9 %, fährt 93 % der Dauer, pendelt 90 min, Rennen Woche 2, krank Woche 4 (9 Tage), Reisewoche 2 [#20797072403]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20797065680: HOBBY, GRAVEL FINISH 193 km/1351 hm in 4 Wochen, Zeit Mo–So [1.75, 1.5, 1.25, 1.0, 1.5, 2.5, 3.5] (13.0 h), Ausfälle 2 %, fährt 94 % der Dauer, krank Woche 1 (12 Tage), Schichtdienst [#20797065680]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20797077541: BEGINNER, ULTRA FINISH 1270 km/25400 hm in 2 Wochen, Zeit Mo–So [1.0, 0.75, 1.0, 1.0, 1.25, 2.75, 2.5] (10.3 h), Ausfälle 17 %, fährt 99 % der Dauer, pendelt 90 min [#20797077541]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20797116204: PERFORMANCE, CRITERIUM GOOD_TIME 53 km/583 hm in 11 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.5, 5.5] (12.0 h), Ausfälle 25 %, fährt 115 % der Dauer, pendelt 30 min, Rennen Woche 5, Reisewoche 3 [#20797116204]
