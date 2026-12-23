# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 993 s (Startwert-Basis 20810 = 2026-12-23). 6 (0.0 %) mit harten Befunden, 76084 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 9 | Startwert 20810127743: Woche ab 2027-01-11: Frische bis -65 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 43058 | 43.1 % | 120961 | Startwert 20810068571: Woche ab 2026-11-09: Frische bis -40 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27344 | 27.3 % | 104992 | Startwert 20810123289: Woche ab 2026-11-16: geplant 101 TSS, 1.8-mal so viel wie zuletzt gefahren (55/Woche, beste Woche 84) |
| # × … – eintönig | 24475 | 24.5 % | 103144 | Startwert 20810062510: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20876 | 20.9 % | 22631 | Startwert 20810062438: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4559 | 4.6 % | 28621 | Startwert 20810071032: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3897 | 3.9 % | 3897 | Startwert 20810063234: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3082 | 3.1 % | 3082 | Startwert 20810072047: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3023 | 3.0 % | 5853 | Startwert 20810074455: Woche ab 2026-11-16: Fitness steigt um 12.7 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2898 | 2.9 % | 2898 | Startwert 20810065243: Event-Tag: Frische -5 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2688 | 2.7 % | 2688 | Startwert 20810065573: Event-Tag: Frische -10 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2303 | 2.3 % | 2303 | Startwert 20810134192: Woche ab 2026-11-30: nach 7 Tagen Krankheit 578 min geplant, mehr als davor (356) |
| Erholungswoche direkt vor dem Tapering | 646 | 0.6 % | 646 | Startwert 20810062942: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 513 | 0.5 % | 513 | Startwert 20810065760: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 110 | 0.1 % | 110 | Startwert 20810116853: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20810127743: AMBITIOUS, ULTRA COMPETE 767 km/19942 hm in 16 Wochen, Zeit Mo–So [1.25, 2.25, 2.0, 1.75, 2.25, 5.75, 4.25] (19.5 h), Ausfälle 16 %, fährt 106 % der Dauer, pendelt 50 min [#20810127743]
- **Frische bis # TSB gefallen** – Startwert 20810068571: PERFORMANCE, ROAD_RACE FINISH 102 km/408 hm in 2 Wochen, Zeit Mo–So [2.75, 1.5, 2.0, 2.5, 3.25, 3.0, 5.75] (20.8 h), Ausfälle 8 %, fährt 119 % der Dauer, pendelt 60 min [#20810068571]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20810123289: BEGINNER, TIME_TRIAL GOOD_TIME 11 km/286 hm in 2 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 0.0, 1.0, 0.0, 0.0] (2.3 h), Ausfälle 2 %, unter der Woche +31 %, fährt 83 % der Dauer [#20810123289]
- **# × … – eintönig** – Startwert 20810062510: AMBITIOUS, GRAN_FONDO FINISH 107 km/1498 hm in 2 Wochen, Zeit Mo–So [1.75, 1.0, 1.25, 0.75, 1.5, 4.0, 4.25] (14.5 h), Ausfälle 16 %, unter der Woche +46 %, fährt 92 % der Dauer, pendelt 90 min [#20810062510]
- **# Belastungswochen am Stück** – Startwert 20810062438: AMBITIOUS, CRITERIUM FINISH 48 km/528 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.5, 4.5] (9.0 h), Ausfälle 7 %, fährt 95 % der Dauer, pendelt 50 min [#20810062438]
- **harte Einheit am Tag nach # min geplant** – Startwert 20810071032: PERFORMANCE, BIKEPACKING COMPETE 843 km/2529 hm in 2 Wochen, Zeit Mo–So [3.25, 3.5, 2.75, 2.25, 2.75, 3.75, 5.25] (23.5 h), Ausfälle 21 %, fährt 90 % der Dauer [#20810071032]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20810063234: AMBITIOUS, GRAVEL COMPETE 105 km/735 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.5, 4.5] (8.0 h), Ausfälle 15 %, fährt 87 % der Dauer, pendelt 40 min, Rennen Woche 2 [#20810063234]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20810072047: PERFORMANCE, BIKEPACKING GOOD_TIME 1511 km/27198 hm in 5 Wochen, Zeit Mo–So [4.25, 3.5, 0.0, 3.25, 4.5, 4.5, 3.0] (23.0 h), Ausfälle 23 %, fährt 128 % der Dauer, pendelt 90 min, Urlaub Woche 2 (1 Wo.), Rennen Woche 5 [#20810072047]
- **Fitness steigt um # CTL** – Startwert 20810074455: PERFORMANCE, GRAVEL COMPETE 201 km/4020 hm in 4 Wochen, Zeit Mo–So [3.25, 2.75, 3.5, 3.0, 3.5, 5.0, 6.75] (27.8 h), Ausfälle 24 %, fährt 97 % der Dauer, Reisewoche 2 [#20810074455]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20810065243: HOBBY, ROAD_RACE COMPETE 166 km/3652 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 2.25, 0.0, 2.5, 0.0, 0.0] (4.8 h), Ausfälle 23 %, fährt 94 % der Dauer, pendelt 60 min, Schichtdienst [#20810065243]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20810065573: HOBBY, GRAN_FONDO GOOD_TIME 149 km/3576 hm in 2 Wochen, Zeit Mo–So [1.25, 1.5, 1.0, 1.0, 1.0, 3.0, 4.0] (12.8 h), Ausfälle 3 %, fährt 105 % der Dauer, pendelt 50 min [#20810065573]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20810134192: AMBITIOUS, ULTRA GOOD_TIME 1373 km/32952 hm in 5 Wochen, Zeit Mo–So [1.0, 2.25, 1.25, 2.0, 1.75, 5.25, 4.5] (18.0 h), Ausfälle 8 %, unter der Woche +24 %, fährt 91 % der Dauer, krank Woche 4 (7 Tage), Reisewoche 1, Schichtdienst [#20810134192]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20810062942: AMBITIOUS, ULTRA FINISH 1148 km/25256 hm in 4 Wochen, Zeit Mo–So [3.5, 1.5, 3.5, 3.0, 3.5, 0.0, 0.0] (15.0 h), Ausfälle 12 %, unter der Woche +28 %, fährt 96 % der Dauer, pendelt 90 min, Rennen Woche 4, krank Woche 1 (11 Tage), Schichtdienst [#20810062942]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20810065760: HOBBY, ULTRA FINISH 812 km/12992 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.75, 2.5] (4.3 h), Ausfälle 4 %, unter der Woche +58 %, fährt 115 % der Dauer, pendelt 90 min [#20810065760]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20810116853: PERFORMANCE, BIKEPACKING GOOD_TIME 290 km/2030 hm in 9 Wochen, Zeit Mo–So [2.75, 0.0, 2.25, 0.0, 0.0, 1.75, 1.0] (7.8 h), Ausfälle 18 %, fährt 126 % der Dauer, Urlaub Woche 8 (3 Wo.), krank Woche 1 (9 Tage), Schichtdienst [#20810116853]
