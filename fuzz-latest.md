# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

78400 zufällige Fahrer in 1502 s (Startwert-Basis 20818 = 2026-12-31). 6 (0.0 %) mit harten Befunden, 59817 (76.3 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 6 | Startwert 20818091578: Woche ab 2027-01-18: Frische bis -71 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 33641 | 42.9 % | 94940 | Startwert 20818062491: Woche ab 2026-11-02: Frische bis -44 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 21483 | 27.4 % | 83562 | Startwert 20818067179: Woche ab 2026-11-16: geplant 314 TSS, 4.6-mal so viel wie zuletzt gefahren (69/Woche, beste Woche 252) |
| # × … – eintönig | 19493 | 24.9 % | 84286 | Startwert 20818062708: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 16455 | 21.0 % | 17848 | Startwert 20818062509: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3663 | 4.7 % | 22895 | Startwert 20818064161: 2026-11-09: harte Einheit (Norwegian Schwelle 6 × 8) am Tag nach 210 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3062 | 3.9 % | 3062 | Startwert 20818065467: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2403 | 3.1 % | 4559 | Startwert 20818065091: Woche ab 2026-11-16: Fitness steigt um 10.3 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2351 | 3.0 % | 2351 | Startwert 20818065576: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2163 | 2.8 % | 2163 | Startwert 20818065886: Event-Tag: Frische -7 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2112 | 2.7 % | 2112 | Startwert 20818064373: Event-Tag: Frische 45 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1795 | 2.3 % | 1795 | Startwert 20818098209: Woche ab 2026-11-30: nach 7 Tagen Krankheit 179 min geplant, mehr als davor (167) |
| Erholungswoche direkt vor dem Tapering | 519 | 0.7 % | 519 | Startwert 20818063463: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 423 | 0.5 % | 423 | Startwert 20818066408: Event-Tag: Frische -13 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 88 | 0.1 % | 88 | Startwert 20818070986: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20818091578: PERFORMANCE, ULTRA COMPETE 1102 km/26448 hm in 12 Wochen, Zeit Mo–So [2.75, 3.25, 1.75, 1.75, 3.5, 6.75, 7.75] (27.5 h), Ausfälle 17 %, fährt 100 % der Dauer, pendelt 40 min [#20818091578]
- **Frische bis # TSB gefallen** – Startwert 20818062491: AMBITIOUS, BIKEPACKING COMPETE 435 km/7395 hm in 2 Wochen, Zeit Mo–So [1.75, 1.75, 1.25, 2.25, 1.75, 4.25, 2.75] (15.8 h), Ausfälle 14 %, fährt 104 % der Dauer, pendelt 70 min [#20818062491]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20818067179: PERFORMANCE, ULTRA FINISH 956 km/21032 hm in 3 Wochen, Zeit Mo–So [2.5, 0.0, 1.5, 2.0, 4.0, 0.0, 0.0] (10.0 h), Ausfälle 21 %, fährt 112 % der Dauer, Reisewoche 2, Schichtdienst [#20818067179]
- **# × … – eintönig** – Startwert 20818062708: AMBITIOUS, BIKEPACKING GOOD_TIME 1430 km/15730 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 1.0, 1.0, 1.0, 3.5, 2.0] (11.8 h), Ausfälle 5 %, fährt 116 % der Dauer, pendelt 40 min, Schichtdienst [#20818062708]
- **# Belastungswochen am Stück** – Startwert 20818062509: AMBITIOUS, GRAVEL GOOD_TIME 58 km/348 hm in 6 Wochen, Zeit Mo–So [1.5, 2.5, 2.5, 1.25, 0.0, 0.0, 0.0] (7.8 h), Ausfälle 20 %, fährt 88 % der Dauer, Rennen Woche 6 [#20818062509]
- **harte Einheit am Tag nach # min geplant** – Startwert 20818064161: PERFORMANCE, BIKEPACKING COMPETE 1500 km/7500 hm in 2 Wochen, Zeit Mo–So [2.0, 0.0, 0.0, 0.0, 1.0, 5.25, 4.25] (12.5 h), Ausfälle 21 %, fährt 114 % der Dauer, pendelt 70 min [#20818064161]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20818065467: BEGINNER, TIME_TRIAL COMPETE 71 km/142 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.5, 3.0] (5.5 h), Ausfälle 15 %, fährt 102 % der Dauer, Rennen Woche 2 [#20818065467]
- **Fitness steigt um # CTL** – Startwert 20818065091: PERFORMANCE, GRAN_FONDO GOOD_TIME 235 km/4465 hm in 4 Wochen, Zeit Mo–So [2.25, 2.75, 3.25, 3.25, 2.25, 6.0, 3.0] (22.8 h), Ausfälle 25 %, fährt 129 % der Dauer [#20818065091]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20818065576: BEGINNER, CRITERIUM COMPETE 47 km/1175 hm in 5 Wochen, Zeit Mo–So [0.75, 0.0, 0.5, 0.5, 0.75, 2.5, 2.25] (7.3 h), Ausfälle 6 %, fährt 125 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20818065576]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20818065886: BEGINNER, ROAD_RACE COMPETE 152 km/1976 hm in 2 Wochen, Zeit Mo–So [1.0, 1.5, 0.75, 1.0, 0.75, 1.75, 3.5] (10.3 h), Ausfälle 5 %, fährt 100 % der Dauer [#20818065886]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20818064373: PERFORMANCE, CRITERIUM GOOD_TIME 33 km/825 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 3.0, 1.75, 3.25, 7.5, 6.25] (25.0 h), Ausfälle 12 %, fährt 88 % der Dauer [#20818064373]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20818098209: BEGINNER, ROAD_RACE FINISH 178 km/2136 hm in 5 Wochen, Zeit Mo–So [0.5, 0.75, 0.0, 0.25, 1.25, 1.5, 0.0] (4.3 h), Ausfälle 20 %, fährt 102 % der Dauer, krank Woche 4 (7 Tage) [#20818098209]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20818063463: PERFORMANCE, GRAN_FONDO GOOD_TIME 208 km/3744 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.25, 3.25] (9.5 h), Ausfälle 11 %, fährt 93 % der Dauer, pendelt 30 min, krank Woche 1 (12 Tage) [#20818063463]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20818066408: BEGINNER, BIKEPACKING FINISH 401 km/802 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.25, 0.25, 0.75, 1.25, 2.75] (6.3 h), Ausfälle 3 %, fährt 93 % der Dauer, pendelt 50 min [#20818066408]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20818070986: PERFORMANCE, GRAN_FONDO FINISH 167 km/4175 hm in 10 Wochen, Zeit Mo–So [2.5, 0.0, 0.0, 2.0, 3.25, 0.0, 0.0] (7.8 h), Ausfälle 14 %, fährt 130 % der Dauer, krank Woche 6 (19 Tage), Reisewoche 2, Schichtdienst [#20818070986]
