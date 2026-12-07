# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

72400 zufällige Fahrer in 1505 s (Startwert-Basis 20794 = 2026-12-07). 5 (0.0 %) mit harten Befunden, 54947 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20794068334: Woche ab 2027-01-11: Frische bis -62 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 31021 | 42.8 % | 87209 | Startwert 20794064318: Woche ab 2026-11-09: Frische bis -43 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 19636 | 27.1 % | 74945 | Startwert 20794119518: Woche ab 2026-11-16: geplant 86 TSS, 1.6-mal so viel wie zuletzt gefahren (55/Woche, beste Woche 69) |
| # × … – eintönig | 17885 | 24.7 % | 75959 | Startwert 20794062702: Woche ab 2026-11-09: 4 × "Grundlage 60 min" – eintönig |
| # Belastungswochen am Stück | 15104 | 20.9 % | 16455 | Startwert 20794062743: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3226 | 4.5 % | 19905 | Startwert 20794069945: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 300 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 2944 | 4.1 % | 2944 | Startwert 20794065799: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2215 | 3.1 % | 4232 | Startwert 20794100041: Woche ab 2026-11-16: Fitness steigt um 10.5 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2137 | 3.0 % | 2137 | Startwert 20794064173: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 1913 | 2.6 % | 1913 | Startwert 20794063190: Event-Tag: Frische 26 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 1890 | 2.6 % | 1890 | Startwert 20794071328: Event-Tag: Frische -10 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1609 | 2.2 % | 1609 | Startwert 20794064440: Woche ab 2026-12-07: nach 7 Tagen Krankheit 380 min geplant, mehr als davor (220) |
| Erholungswoche direkt vor dem Tapering | 476 | 0.7 % | 476 | Startwert 20794082148: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 366 | 0.5 % | 366 | Startwert 20794083517: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 68 | 0.1 % | 68 | Startwert 20794081315: Woche ab 2026-12-07: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20794068334: AMBITIOUS, GRAVEL COMPETE 158 km/948 hm in 11 Wochen, Zeit Mo–So [1.25, 1.5, 2.0, 1.5, 1.75, 4.5, 5.25] (17.8 h), Ausfälle 4 %, fährt 109 % der Dauer [#20794068334]
- **Frische bis # TSB gefallen** – Startwert 20794064318: AMBITIOUS, GRAN_FONDO FINISH 119 km/2856 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 1.25, 1.25, 2.25, 3.0] (9.5 h), Ausfälle 2 %, fährt 121 % der Dauer, pendelt 70 min, Schichtdienst [#20794064318]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20794119518: BEGINNER, ULTRA GOOD_TIME 641 km/5128 hm in 2 Wochen, Zeit Mo–So [0.75, 1.75, 0.0, 0.0, 0.0, 0.0, 0.0] (2.5 h), Ausfälle 10 %, fährt 100 % der Dauer [#20794119518]
- **# × … – eintönig** – Startwert 20794062702: HOBBY, GRAN_FONDO GOOD_TIME 135 km/405 hm in 2 Wochen, Zeit Mo–So [1.75, 2.75, 2.75, 0.0, 2.5, 1.0, 2.25] (13.0 h), Ausfälle 24 %, fährt 93 % der Dauer [#20794062702]
- **# Belastungswochen am Stück** – Startwert 20794062743: AMBITIOUS, TIME_TRIAL GOOD_TIME 71 km/284 hm in 6 Wochen, Zeit Mo–So [0.0, 1.5, 1.5, 1.75, 2.5, 1.0, 0.0] (8.3 h), Ausfälle 24 %, fährt 78 % der Dauer [#20794062743]
- **harte Einheit am Tag nach # min geplant** – Startwert 20794069945: PERFORMANCE, ULTRA GOOD_TIME 1111 km/17776 hm in 2 Wochen, Zeit Mo–So [1.75, 2.0, 0.0, 2.5, 0.0, 2.5, 4.25] (13.0 h), Ausfälle 12 %, fährt 121 % der Dauer, pendelt 60 min, Schichtdienst [#20794069945]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20794065799: HOBBY, TIME_TRIAL FINISH 76 km/608 hm in 5 Wochen, Zeit Mo–So [1.5, 1.5, 1.5, 1.25, 1.5, 3.5, 2.0] (12.8 h), Ausfälle 23 %, fährt 126 % der Dauer, pendelt 40 min, Rennen Woche 2 [#20794065799]
- **Fitness steigt um # CTL** – Startwert 20794100041: PERFORMANCE, BIKEPACKING FINISH 772 km/7720 hm in 4 Wochen, Zeit Mo–So [2.75, 1.5, 2.5, 1.5, 3.25, 8.0, 6.25] (25.8 h), Ausfälle 3 %, fährt 110 % der Dauer, pendelt 80 min [#20794100041]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20794064173: AMBITIOUS, ULTRA GOOD_TIME 1296 km/3888 hm in 5 Wochen, Zeit Mo–So [1.75, 2.0, 1.5, 2.0, 2.25, 4.25, 3.0] (16.8 h), Ausfälle 16 %, fährt 102 % der Dauer, pendelt 80 min, Urlaub Woche 2 (1 Wo.) [#20794064173]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20794063190: PERFORMANCE, CRITERIUM COMPETE 65 km/585 hm in 2 Wochen, Zeit Mo–So [3.0, 2.75, 1.75, 2.25, 1.75, 3.0, 3.25] (17.8 h), Ausfälle 6 %, fährt 76 % der Dauer [#20794063190]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20794071328: BEGINNER, TIME_TRIAL GOOD_TIME 14 km/70 hm in 2 Wochen, Zeit Mo–So [0.75, 0.0, 0.0, 0.0, 1.25, 0.0, 2.25] (4.3 h), Ausfälle 10 %, fährt 83 % der Dauer, pendelt 90 min [#20794071328]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20794064440: AMBITIOUS, ULTRA FINISH 706 km/3530 hm in 6 Wochen, Zeit Mo–So [0.0, 1.5, 0.0, 1.5, 1.0, 3.5, 4.0] (11.5 h), Ausfälle 23 %, fährt 107 % der Dauer, krank Woche 5 (7 Tage) [#20794064440]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20794082148: BEGINNER, BIKEPACKING GOOD_TIME 305 km/4575 hm in 4 Wochen, Zeit Mo–So [1.0, 0.5, 0.5, 0.0, 0.75, 1.0, 1.25] (5.0 h), Ausfälle 6 %, fährt 85 % der Dauer, krank Woche 1 (11 Tage) [#20794082148]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20794083517: BEGINNER, BIKEPACKING FINISH 448 km/8064 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.25, 0.5, 1.0, 0.0, 0.0] (2.8 h), Ausfälle 19 %, unter der Woche +22 %, fährt 93 % der Dauer, pendelt 90 min [#20794083517]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20794081315: BEGINNER, ROAD_RACE FINISH 158 km/1106 hm in 11 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.75, 1.5] (3.3 h), Ausfälle 3 %, fährt 110 % der Dauer, pendelt 70 min, Rennen Woche 4, Reisewoche 1 [#20794081315]
