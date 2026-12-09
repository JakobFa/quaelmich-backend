# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

79200 zufällige Fahrer in 1503 s (Startwert-Basis 20796 = 2026-12-09). 6 (0.0 %) mit harten Befunden, 59981 (75.7 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 6 | Startwert 20796120102: Woche ab 2026-12-14: Frische bis -64 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 33683 | 42.5 % | 94229 | Startwert 20796065630: Woche ab 2026-11-02: Frische bis -43 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 21351 | 27.0 % | 81705 | Startwert 20796073900: Woche ab 2026-11-16: geplant 86 TSS, 1.6-mal so viel wie zuletzt gefahren (53/Woche, beste Woche 63) |
| # × … – eintönig | 20266 | 25.6 % | 88464 | Startwert 20796062583: Woche ab 2026-11-02: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 16116 | 20.3 % | 17507 | Startwert 20796063782: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3301 | 4.2 % | 20356 | Startwert 20796083237: 2026-11-09: harte Einheit (VO2max 6 × 2) am Tag nach 195 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3129 | 4.0 % | 3129 | Startwert 20796062518: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2366 | 3.0 % | 2366 | Startwert 20796069841: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2152 | 2.7 % | 4052 | Startwert 20796093140: Woche ab 2026-11-16: Fitness steigt um 8.5 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2051 | 2.6 % | 2051 | Startwert 20796063810: Event-Tag: Frische 26 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2042 | 2.6 % | 2042 | Startwert 20796062511: Event-Tag: Frische -6 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1792 | 2.3 % | 1792 | Startwert 20796069755: Woche ab 2026-12-07: nach 7 Tagen Krankheit 105 min geplant, mehr als davor (95) |
| Erholungswoche direkt vor dem Tapering | 529 | 0.7 % | 529 | Startwert 20796069724: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 388 | 0.5 % | 388 | Startwert 20796081232: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 99 | 0.1 % | 99 | Startwert 20796067049: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20796120102: AMBITIOUS, BIKEPACKING GOOD_TIME 1072 km/26800 hm in 11 Wochen, Zeit Mo–So [1.5, 1.5, 2.25, 2.0, 1.5, 5.5, 6.0] (20.3 h), Ausfälle 12 %, fährt 83 % der Dauer, pendelt 50 min [#20796120102]
- **Frische bis # TSB gefallen** – Startwert 20796065630: PERFORMANCE, TIME_TRIAL GOOD_TIME 70 km/840 hm in 2 Wochen, Zeit Mo–So [2.5, 3.0, 2.75, 2.75, 3.25, 4.25, 6.25] (24.8 h), Ausfälle 19 %, fährt 116 % der Dauer [#20796065630]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20796073900: BEGINNER, TIME_TRIAL COMPETE 86 km/172 hm in 2 Wochen, Zeit Mo–So [0.0, 0.5, 1.75, 0.0, 0.0, 0.0, 0.0] (2.3 h), Ausfälle 13 %, unter der Woche +29 %, fährt 116 % der Dauer [#20796073900]
- **# × … – eintönig** – Startwert 20796062583: BEGINNER, GRAN_FONDO GOOD_TIME 233 km/4427 hm in 2 Wochen, Zeit Mo–So [0.5, 0.75, 1.0, 0.0, 1.0, 1.0, 1.5] (5.8 h), Ausfälle 2 %, fährt 127 % der Dauer, pendelt 40 min [#20796062583]
- **# Belastungswochen am Stück** – Startwert 20796063782: PERFORMANCE, GRAVEL GOOD_TIME 107 km/1498 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.75, 2.5] (7.3 h), Ausfälle 10 %, fährt 101 % der Dauer, pendelt 30 min [#20796063782]
- **harte Einheit am Tag nach # min geplant** – Startwert 20796083237: HOBBY, GRAN_FONDO FINISH 82 km/1312 hm in 2 Wochen, Zeit Mo–So [1.5, 1.5, 1.75, 1.0, 2.0, 3.0, 3.0] (13.8 h), Ausfälle 22 %, fährt 108 % der Dauer, Schichtdienst [#20796083237]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20796062518: BEGINNER, GRAN_FONDO COMPETE 100 km/200 hm in 5 Wochen, Zeit Mo–So [0.5, 0.5, 0.0, 0.0, 0.0, 1.0, 0.75] (2.8 h), Ausfälle 9 %, fährt 116 % der Dauer, Urlaub Woche 2 (2 Wo.), Rennen Woche 2, Reisewoche 2 [#20796062518]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20796069841: BEGINNER, GRAN_FONDO FINISH 236 km/4720 hm in 5 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.0, 0.0, 1.75, 0.0] (3.5 h), Ausfälle 9 %, fährt 108 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20796069841]
- **Fitness steigt um # CTL** – Startwert 20796093140: PERFORMANCE, GRAVEL GOOD_TIME 186 km/930 hm in 4 Wochen, Zeit Mo–So [2.25, 3.5, 1.75, 2.0, 2.75, 4.25, 3.75] (20.3 h), Ausfälle 11 %, unter der Woche +57 %, fährt 114 % der Dauer, pendelt 90 min [#20796093140]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20796063810: PERFORMANCE, GRAN_FONDO COMPETE 167 km/2839 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.25, 0.0, 0.0, 7.0, 6.0] (14.3 h), Ausfälle 21 %, fährt 80 % der Dauer [#20796063810]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20796062511: BEGINNER, ULTRA GOOD_TIME 1217 km/31642 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 0.25, 0.5, 1.75, 0.0, 1.25] (4.8 h), Ausfälle 17 %, fährt 120 % der Dauer, pendelt 50 min [#20796062511]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20796069755: BEGINNER, GRAN_FONDO FINISH 246 km/5412 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.75, 0.0, 0.0, 2.0] (2.8 h), Ausfälle 16 %, fährt 129 % der Dauer, krank Woche 5 (7 Tage) [#20796069755]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20796069724: BEGINNER, GRAN_FONDO COMPETE 127 km/508 hm in 4 Wochen, Zeit Mo–So [0.0, 2.25, 0.5, 1.75, 0.0, 0.5, 0.75] (5.8 h), Ausfälle 2 %, unter der Woche +38 %, fährt 80 % der Dauer, krank Woche 1 (11 Tage) [#20796069724]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20796081232: BEGINNER, CRITERIUM FINISH 37 km/111 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.0, 2.0, 0.0, 1.5] (5.3 h), Ausfälle 20 %, fährt 103 % der Dauer, pendelt 70 min [#20796081232]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20796067049: BEGINNER, ULTRA COMPETE 1021 km/11231 hm in 9 Wochen, Zeit Mo–So [0.0, 1.0, 0.25, 1.0, 1.0, 2.75, 1.75] (7.8 h), Ausfälle 8 %, unter der Woche +26 %, fährt 92 % der Dauer, Rennen Woche 3, Reisewoche 1 [#20796067049]
