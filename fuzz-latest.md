# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

75200 zufällige Fahrer in 1501 s (Startwert-Basis 20800 = 2026-12-13). 5 (0.0 %) mit harten Befunden, 57033 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20800126528: Woche ab 2027-03-29: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 32264 | 42.9 % | 90988 | Startwert 20800063526: Woche ab 2026-11-02: Frische bis -37 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 20564 | 27.3 % | 78936 | Startwert 20800120088: Woche ab 2026-11-16: geplant 86 TSS, 1.5-mal so viel wie zuletzt gefahren (56/Woche, beste Woche 63) |
| # × … – eintönig | 18312 | 24.4 % | 77234 | Startwert 20800062988: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 15644 | 20.8 % | 16980 | Startwert 20800062639: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3370 | 4.5 % | 20880 | Startwert 20800063526: 2026-11-09: harte Einheit (Berg-Wiederholungen 5 × 5) am Tag nach 300 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 2959 | 3.9 % | 2959 | Startwert 20800064187: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2370 | 3.2 % | 2370 | Startwert 20800066072: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2350 | 3.1 % | 4505 | Startwert 20800062768: Woche ab 2026-11-16: Fitness steigt um 9.0 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2109 | 2.8 % | 2109 | Startwert 20800064287: Event-Tag: Frische -7 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2020 | 2.7 % | 2020 | Startwert 20800063763: Event-Tag: Frische 26 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1714 | 2.3 % | 1714 | Startwert 20800086782: Woche ab 2026-11-30: nach 7 Tagen Krankheit 351 min geplant, mehr als davor (345) |
| Erholungswoche direkt vor dem Tapering | 492 | 0.7 % | 492 | Startwert 20800063150: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 370 | 0.5 % | 370 | Startwert 20800068198: Event-Tag: Frische -11 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 89 | 0.1 % | 89 | Startwert 20800101674: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20800126528: AMBITIOUS, ULTRA COMPETE 805 km/20930 hm in 28 Wochen, Zeit Mo–So [2.0, 1.25, 1.25, 1.5, 2.0, 5.5, 5.5] (19.0 h), Ausfälle 1 %, unter der Woche +36 %, fährt 104 % der Dauer, krank Woche 17 (17 Tage), Schichtdienst [#20800126528]
- **Frische bis # TSB gefallen** – Startwert 20800063526: AMBITIOUS, GRAN_FONDO COMPETE 156 km/4056 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 1.75, 1.25, 1.25, 4.5, 4.5] (15.0 h), Ausfälle 20 %, fährt 98 % der Dauer, pendelt 80 min, Schichtdienst [#20800063526]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20800120088: BEGINNER, TIME_TRIAL COMPETE 36 km/180 hm in 2 Wochen, Zeit Mo–So [0.5, 0.0, 2.0, 0.0, 0.0, 0.0, 0.0] (2.5 h), Ausfälle 4 %, fährt 114 % der Dauer [#20800120088]
- **# × … – eintönig** – Startwert 20800062988: HOBBY, BIKEPACKING FINISH 241 km/4820 hm in 2 Wochen, Zeit Mo–So [0.75, 1.75, 0.75, 1.0, 0.75, 1.0, 0.0] (6.0 h), Ausfälle 3 %, fährt 114 % der Dauer, pendelt 60 min [#20800062988]
- **# Belastungswochen am Stück** – Startwert 20800062639: HOBBY, ULTRA GOOD_TIME 571 km/2855 hm in 6 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 2.75, 2.5, 0.0, 1.75] (8.3 h), Ausfälle 2 %, fährt 96 % der Dauer, Schichtdienst [#20800062639]
- **harte Einheit am Tag nach # min geplant** – Startwert 20800063526: AMBITIOUS, GRAN_FONDO COMPETE 156 km/4056 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 1.75, 1.25, 1.25, 4.5, 4.5] (15.0 h), Ausfälle 20 %, fährt 98 % der Dauer, pendelt 80 min, Schichtdienst [#20800063526]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20800064187: AMBITIOUS, TIME_TRIAL GOOD_TIME 60 km/900 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 5.25, 3.5] (8.8 h), Ausfälle 13 %, fährt 102 % der Dauer, Rennen Woche 2, krank Woche 5 (11 Tage), Schichtdienst [#20800064187]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20800066072: PERFORMANCE, ULTRA COMPETE 1122 km/15708 hm in 5 Wochen, Zeit Mo–So [1.75, 3.25, 3.0, 3.0, 1.5, 6.25, 5.5] (24.3 h), Ausfälle 14 %, fährt 96 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20800066072]
- **Fitness steigt um # CTL** – Startwert 20800062768: HOBBY, GRAVEL COMPETE 220 km/1100 hm in 4 Wochen, Zeit Mo–So [0.75, 1.5, 0.75, 1.75, 1.5, 2.25, 3.75] (12.3 h), Ausfälle 14 %, fährt 86 % der Dauer, pendelt 90 min, Reisewoche 1, Schichtdienst [#20800062768]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20800064287: AMBITIOUS, ROAD_RACE COMPETE 201 km/2613 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.5, 0.75, 3.0, 2.0, 0.0] (7.3 h), Ausfälle 6 %, fährt 112 % der Dauer, pendelt 60 min [#20800064287]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20800063763: PERFORMANCE, CRITERIUM GOOD_TIME 62 km/558 hm in 2 Wochen, Zeit Mo–So [3.25, 0.0, 0.0, 3.75, 1.0, 2.0, 3.5] (13.5 h), Ausfälle 7 %, fährt 85 % der Dauer [#20800063763]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20800086782: BEGINNER, ROAD_RACE GOOD_TIME 94 km/1692 hm in 5 Wochen, Zeit Mo–So [1.25, 1.0, 1.5, 0.75, 1.25, 1.25, 3.5] (10.5 h), Ausfälle 17 %, fährt 76 % der Dauer, pendelt 40 min, Urlaub Woche 2 (2 Wo.), krank Woche 4 (7 Tage), Schichtdienst [#20800086782]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20800063150: HOBBY, GRAVEL COMPETE 128 km/384 hm in 4 Wochen, Zeit Mo–So [0.75, 0.0, 0.0, 1.0, 1.0, 1.0, 1.5] (5.3 h), Ausfälle 2 %, fährt 85 % der Dauer, Rennen Woche 3, krank Woche 1 (11 Tage) [#20800063150]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20800068198: BEGINNER, BIKEPACKING FINISH 1033 km/18594 hm in 2 Wochen, Zeit Mo–So [1.0, 1.75, 0.0, 0.0, 1.5, 0.0, 1.0] (5.3 h), Ausfälle 25 %, fährt 114 % der Dauer, pendelt 70 min [#20800068198]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20800101674: PERFORMANCE, CRITERIUM GOOD_TIME 44 km/440 hm in 10 Wochen, Zeit Mo–So [3.25, 1.25, 3.75, 1.0, 0.0, 1.25, 1.75] (12.3 h), Ausfälle 8 %, fährt 127 % der Dauer, pendelt 80 min, Rennen Woche 3 [#20800101674]
