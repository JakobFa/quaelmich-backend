# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

71200 zufällige Fahrer in 1503 s (Startwert-Basis 20790 = 2026-12-03). 1 (0.0 %) mit harten Befunden, 54088 (76.0 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 1 | 0.0 % | 1 | Startwert 20790071276: Woche ab 2027-03-29: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 30466 | 42.8 % | 85417 | Startwert 20790062521: Woche ab 2026-11-02: Frische bis -36 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 19363 | 27.2 % | 73740 | Startwert 20790062429: Woche ab 2026-11-16: geplant 261 TSS, 1.5-mal so viel wie zuletzt gefahren (172/Woche, beste Woche 217) |
| # × … – eintönig | 17879 | 25.1 % | 75764 | Startwert 20790062829: Woche ab 2026-11-02: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 14677 | 20.6 % | 15924 | Startwert 20790062424: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 2980 | 4.2 % | 18577 | Startwert 20790070873: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 2895 | 4.1 % | 2895 | Startwert 20790065681: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2173 | 3.1 % | 2173 | Startwert 20790066628: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 1952 | 2.7 % | 3686 | Startwert 20790068265: Woche ab 2026-11-16: Fitness steigt um 9.3 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 1857 | 2.6 % | 1857 | Startwert 20790063312: Event-Tag: Frische 32 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 1815 | 2.5 % | 1815 | Startwert 20790062824: Event-Tag: Frische -14 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1645 | 2.3 % | 1645 | Startwert 20790098470: Woche ab 2026-11-30: nach 7 Tagen Krankheit 315 min geplant, mehr als davor (291) |
| Erholungswoche direkt vor dem Tapering | 467 | 0.7 % | 467 | Startwert 20790063183: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 392 | 0.6 % | 392 | Startwert 20790066124: Event-Tag: Frische -13 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 74 | 0.1 % | 74 | Startwert 20790080001: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20790071276: PERFORMANCE, GRAN_FONDO COMPETE 208 km/4576 hm in 26 Wochen, Zeit Mo–So [1.75, 2.75, 3.25, 3.5, 3.25, 7.0, 7.0] (28.5 h), Ausfälle 22 %, fährt 109 % der Dauer [#20790071276]
- **Frische bis # TSB gefallen** – Startwert 20790062521: AMBITIOUS, GRAN_FONDO FINISH 211 km/5064 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 2.5, 2.5, 1.25, 3.25, 5.75] (18.5 h), Ausfälle 4 %, fährt 117 % der Dauer [#20790062521]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20790062429: AMBITIOUS, BIKEPACKING GOOD_TIME 948 km/17064 hm in 3 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.25, 0.0, 3.25, 3.75] (8.3 h), Ausfälle 14 %, fährt 92 % der Dauer [#20790062429]
- **# × … – eintönig** – Startwert 20790062829: AMBITIOUS, TIME_TRIAL FINISH 36 km/648 hm in 2 Wochen, Zeit Mo–So [1.0, 1.0, 0.75, 1.25, 1.0, 3.0, 2.25] (10.3 h), Ausfälle 8 %, fährt 106 % der Dauer [#20790062829]
- **# Belastungswochen am Stück** – Startwert 20790062424: AMBITIOUS, CRITERIUM FINISH 43 km/860 hm in 6 Wochen, Zeit Mo–So [1.5, 1.25, 1.5, 2.25, 1.25, 3.25, 5.25] (16.3 h), Ausfälle 25 %, fährt 130 % der Dauer, krank Woche 6 (5 Tage) [#20790062424]
- **harte Einheit am Tag nach # min geplant** – Startwert 20790070873: PERFORMANCE, ULTRA FINISH 1374 km/2748 hm in 2 Wochen, Zeit Mo–So [2.0, 0.0, 0.0, 1.5, 2.5, 3.5, 5.75] (15.3 h), Ausfälle 8 %, fährt 87 % der Dauer [#20790070873]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20790065681: BEGINNER, GRAN_FONDO GOOD_TIME 140 km/840 hm in 5 Wochen, Zeit Mo–So [1.5, 0.75, 1.0, 1.0, 0.0, 0.25, 1.75] (6.3 h), Ausfälle 21 %, fährt 100 % der Dauer, Rennen Woche 2, krank Woche 5 (6 Tage) [#20790065681]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20790066628: BEGINNER, BIKEPACKING GOOD_TIME 899 km/12586 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.25, 1.0] (2.3 h), Ausfälle 5 %, fährt 93 % der Dauer, Urlaub Woche 2 (1 Wo.), krank Woche 4 (11 Tage) [#20790066628]
- **Fitness steigt um # CTL** – Startwert 20790068265: PERFORMANCE, GRAVEL GOOD_TIME 143 km/858 hm in 4 Wochen, Zeit Mo–So [2.0, 2.25, 2.25, 3.5, 3.0, 7.0, 5.25] (25.3 h), Ausfälle 7 %, fährt 125 % der Dauer, Reisewoche 2 [#20790068265]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20790063312: PERFORMANCE, CRITERIUM COMPETE 50 km/250 hm in 2 Wochen, Zeit Mo–So [3.0, 0.0, 3.25, 2.75, 0.75, 2.75, 3.5] (16.0 h), Ausfälle 17 %, fährt 82 % der Dauer [#20790063312]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20790062824: AMBITIOUS, BIKEPACKING GOOD_TIME 686 km/4802 hm in 2 Wochen, Zeit Mo–So [2.5, 1.75, 1.75, 1.75, 1.25, 3.25, 5.5] (17.8 h), Ausfälle 11 %, fährt 119 % der Dauer, pendelt 70 min [#20790062824]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20790098470: BEGINNER, GRAN_FONDO FINISH 178 km/4450 hm in 5 Wochen, Zeit Mo–So [0.5, 0.75, 1.0, 0.75, 1.0, 1.75, 3.0] (8.8 h), Ausfälle 23 %, unter der Woche +50 %, fährt 126 % der Dauer, Rennen Woche 3, krank Woche 4 (7 Tage) [#20790098470]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20790063183: PERFORMANCE, CRITERIUM GOOD_TIME 39 km/897 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.5, 4.75] (7.3 h), Ausfälle 14 %, fährt 129 % der Dauer, pendelt 60 min, krank Woche 1 (12 Tage) [#20790063183]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20790066124: BEGINNER, GRAN_FONDO FINISH 180 km/2700 hm in 2 Wochen, Zeit Mo–So [1.25, 1.25, 0.75, 1.5, 1.25, 1.25, 3.5] (10.8 h), Ausfälle 23 %, fährt 115 % der Dauer, pendelt 50 min [#20790066124]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20790080001: HOBBY, CRITERIUM FINISH 63 km/1260 hm in 9 Wochen, Zeit Mo–So [1.0, 1.5, 1.75, 0.75, 1.5, 1.5, 1.75] (9.8 h), Ausfälle 22 %, fährt 110 % der Dauer, Reisewoche 2 [#20790080001]
