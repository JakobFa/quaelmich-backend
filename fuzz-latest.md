# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1086 s (Startwert-Basis 20809 = 2026-12-22). 11 (0.0 %) mit harten Befunden, 75907 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 11 | 0.0 % | 14 | Startwert 20809134309: Woche ab 2026-11-02: Frische bis -63 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42760 | 42.8 % | 120050 | Startwert 20809063135: Woche ab 2026-11-02: Frische bis -41 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27216 | 27.2 % | 103173 | Startwert 20809065015: Woche ab 2026-11-16: geplant 212 TSS, 1.7-mal so viel wie zuletzt gefahren (127/Woche, beste Woche 175) |
| # × … – eintönig | 24789 | 24.8 % | 105612 | Startwert 20809063018: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20716 | 20.7 % | 22414 | Startwert 20809062603: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4426 | 4.4 % | 26613 | Startwert 20809062439: 2026-11-09: harte Einheit (Norwegian Schwelle 6 × 8) am Tag nach 345 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4017 | 4.0 % | 4017 | Startwert 20809062463: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3157 | 3.2 % | 3157 | Startwert 20809064959: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2892 | 2.9 % | 5533 | Startwert 20809070555: Woche ab 2026-11-16: Fitness steigt um 9.7 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2673 | 2.7 % | 2673 | Startwert 20809063135: Event-Tag: Frische 46 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2667 | 2.7 % | 2667 | Startwert 20809063187: Event-Tag: Frische 31 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2256 | 2.3 % | 2256 | Startwert 20809063466: Woche ab 2026-12-14: nach 16 Tagen Krankheit 100 min geplant, mehr als davor (97) |
| Erholungswoche direkt vor dem Tapering | 678 | 0.7 % | 678 | Startwert 20809066659: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 494 | 0.5 % | 494 | Startwert 20809076892: Event-Tag: Frische -11 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 131 | 0.1 % | 131 | Startwert 20809076652: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20809134309: PERFORMANCE, BIKEPACKING COMPETE 1505 km/9030 hm in 6 Wochen, Zeit Mo–So [3.5, 3.5, 2.5, 3.5, 3.0, 8.0, 8.0] (32.0 h), Ausfälle 17 %, unter der Woche +21 %, fährt 85 % der Dauer, Rennen Woche 4 [#20809134309]
- **Frische bis # TSB gefallen** – Startwert 20809063135: PERFORMANCE, ROAD_RACE GOOD_TIME 191 km/4202 hm in 2 Wochen, Zeit Mo–So [3.0, 1.75, 1.75, 1.75, 2.75, 5.5, 7.5] (24.0 h), Ausfälle 21 %, unter der Woche +33 %, fährt 80 % der Dauer [#20809063135]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20809065015: AMBITIOUS, ULTRA COMPETE 1004 km/25100 hm in 3 Wochen, Zeit Mo–So [1.0, 0.5, 3.0, 0.0, 0.0, 1.5, 0.75] (6.8 h), Ausfälle 4 %, fährt 104 % der Dauer, Reisewoche 2 [#20809065015]
- **# × … – eintönig** – Startwert 20809063018: PERFORMANCE, CRITERIUM COMPETE 49 km/637 hm in 2 Wochen, Zeit Mo–So [2.25, 1.5, 1.5, 0.0, 1.5, 3.5, 4.5] (14.8 h), Ausfälle 3 %, fährt 116 % der Dauer [#20809063018]
- **# Belastungswochen am Stück** – Startwert 20809062603: PERFORMANCE, CRITERIUM FINISH 61 km/1220 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.75, 3.25] (6.0 h), Ausfälle 4 %, unter der Woche +52 %, fährt 79 % der Dauer, Reisewoche 6 [#20809062603]
- **harte Einheit am Tag nach # min geplant** – Startwert 20809062439: PERFORMANCE, BIKEPACKING COMPETE 579 km/8685 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.0, 1.0, 4.25, 5.75] (12.8 h), Ausfälle 5 %, fährt 92 % der Dauer [#20809062439]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20809062463: PERFORMANCE, CRITERIUM COMPETE 30 km/300 hm in 5 Wochen, Zeit Mo–So [0.0, 2.25, 0.0, 2.5, 2.75, 6.0, 5.0] (18.5 h), Ausfälle 15 %, unter der Woche +29 %, fährt 101 % der Dauer, pendelt 70 min, Rennen Woche 2 [#20809062463]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20809064959: AMBITIOUS, BIKEPACKING COMPETE 767 km/9204 hm in 5 Wochen, Zeit Mo–So [0.75, 0.0, 0.5, 0.0, 0.0, 1.75, 2.75] (5.8 h), Ausfälle 4 %, fährt 82 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20809064959]
- **Fitness steigt um # CTL** – Startwert 20809070555: PERFORMANCE, GRAN_FONDO GOOD_TIME 179 km/3759 hm in 4 Wochen, Zeit Mo–So [3.25, 4.0, 0.0, 4.0, 1.5, 3.75, 3.0] (19.5 h), Ausfälle 19 %, fährt 128 % der Dauer, pendelt 80 min, Rennen Woche 4, Schichtdienst [#20809070555]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20809063135: PERFORMANCE, ROAD_RACE GOOD_TIME 191 km/4202 hm in 2 Wochen, Zeit Mo–So [3.0, 1.75, 1.75, 1.75, 2.75, 5.5, 7.5] (24.0 h), Ausfälle 21 %, unter der Woche +33 %, fährt 80 % der Dauer [#20809063135]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20809063187: PERFORMANCE, TIME_TRIAL COMPETE 71 km/497 hm in 2 Wochen, Zeit Mo–So [0.0, 2.0, 1.25, 0.75, 2.75, 4.5, 4.75] (16.0 h), Ausfälle 12 %, fährt 93 % der Dauer [#20809063187]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20809063466: PERFORMANCE, BIKEPACKING GOOD_TIME 1688 km/23632 hm in 6 Wochen, Zeit Mo–So [2.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0] (3.0 h), Ausfälle 15 %, unter der Woche +30 %, fährt 90 % der Dauer, Urlaub Woche 2 (3 Wo.), krank Woche 4 (16 Tage) [#20809063466]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20809066659: PERFORMANCE, ULTRA FINISH 1393 km/15323 hm in 4 Wochen, Zeit Mo–So [0.75, 1.5, 2.5, 1.25, 0.0, 3.25, 4.5] (13.8 h), Ausfälle 8 %, fährt 115 % der Dauer, krank Woche 1 (12 Tage), Schichtdienst [#20809066659]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20809076892: BEGINNER, CRITERIUM FINISH 63 km/252 hm in 2 Wochen, Zeit Mo–So [1.75, 1.75, 0.25, 1.5, 1.75, 0.0, 0.75] (7.8 h), Ausfälle 5 %, fährt 88 % der Dauer, pendelt 80 min [#20809076892]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20809076652: PERFORMANCE, GRAN_FONDO FINISH 107 km/2354 hm in 10 Wochen, Zeit Mo–So [2.5, 0.0, 2.0, 0.0, 2.5, 3.5, 0.0] (10.5 h), Ausfälle 22 %, fährt 98 % der Dauer, Rennen Woche 10, Reisewoche 1 [#20809076652]
