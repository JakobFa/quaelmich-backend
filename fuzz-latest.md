# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

98000 zufällige Fahrer in 1500 s (Startwert-Basis 20813 = 2026-12-26). 3 (0.0 %) mit harten Befunden, 74276 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 3 | 0.0 % | 3 | Startwert 20813106648: Woche ab 2026-11-23: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 41842 | 42.7 % | 117329 | Startwert 20813062718: Woche ab 2026-11-09: Frische bis -36 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 26584 | 27.1 % | 101659 | Startwert 20813063135: Woche ab 2026-11-16: geplant 194 TSS, 2.2-mal so viel wie zuletzt gefahren (88/Woche, beste Woche 175) |
| # × … – eintönig | 24366 | 24.9 % | 103023 | Startwert 20813062519: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20504 | 20.9 % | 22274 | Startwert 20813062485: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4352 | 4.4 % | 26911 | Startwert 20813064794: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 210 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3859 | 3.9 % | 3859 | Startwert 20813062523: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2978 | 3.0 % | 2978 | Startwert 20813069404: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2854 | 2.9 % | 5411 | Startwert 20813072471: Woche ab 2026-11-16: Fitness steigt um 9.5 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2686 | 2.7 % | 2686 | Startwert 20813064042: Event-Tag: Frische -11 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2564 | 2.6 % | 2564 | Startwert 20813063290: Event-Tag: Frische -6 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2163 | 2.2 % | 2163 | Startwert 20813109274: Woche ab 2026-11-30: nach 7 Tagen Krankheit 90 min geplant, mehr als davor (85) |
| Erholungswoche direkt vor dem Tapering | 635 | 0.6 % | 635 | Startwert 20813071106: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 504 | 0.5 % | 504 | Startwert 20813062940: Event-Tag: Frische -11 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 119 | 0.1 % | 119 | Startwert 20813114067: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20813106648: PERFORMANCE, ULTRA GOOD_TIME 1150 km/21850 hm in 4 Wochen, Zeit Mo–So [2.25, 3.0, 3.25, 3.5, 3.5, 4.25, 8.0] (27.8 h), Ausfälle 25 %, fährt 107 % der Dauer, pendelt 30 min [#20813106648]
- **Frische bis # TSB gefallen** – Startwert 20813062718: HOBBY, GRAN_FONDO GOOD_TIME 100 km/1300 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.5, 0.5, 2.25, 3.0] (7.3 h), Ausfälle 5 %, fährt 127 % der Dauer, pendelt 40 min [#20813062718]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20813063135: HOBBY, TIME_TRIAL COMPETE 85 km/1785 hm in 3 Wochen, Zeit Mo–So [0.5, 2.25, 1.5, 1.5, 0.0, 0.0, 1.0] (6.8 h), Ausfälle 2 %, fährt 114 % der Dauer, krank Woche 1 (15 Tage) [#20813063135]
- **# × … – eintönig** – Startwert 20813062519: HOBBY, TIME_TRIAL GOOD_TIME 12 km/264 hm in 2 Wochen, Zeit Mo–So [1.75, 1.75, 2.0, 1.5, 1.25, 2.5, 2.0] (12.8 h), Ausfälle 19 %, unter der Woche +42 %, fährt 77 % der Dauer [#20813062519]
- **# Belastungswochen am Stück** – Startwert 20813062485: HOBBY, TIME_TRIAL COMPETE 14 km/294 hm in 6 Wochen, Zeit Mo–So [2.25, 0.0, 0.0, 0.0, 1.75, 0.0, 2.0] (6.0 h), Ausfälle 3 %, fährt 87 % der Dauer, Reisewoche 6, Schichtdienst [#20813062485]
- **harte Einheit am Tag nach # min geplant** – Startwert 20813064794: HOBBY, BIKEPACKING GOOD_TIME 1533 km/18396 hm in 2 Wochen, Zeit Mo–So [1.75, 1.0, 2.0, 0.75, 1.5, 1.75, 4.75] (13.5 h), Ausfälle 21 %, unter der Woche +51 %, fährt 87 % der Dauer, Schichtdienst [#20813064794]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20813062523: HOBBY, ROAD_RACE COMPETE 118 km/2242 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.75, 0.0] (2.8 h), Ausfälle 20 %, unter der Woche +26 %, fährt 104 % der Dauer, pendelt 20 min, Rennen Woche 2 [#20813062523]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20813069404: PERFORMANCE, GRAVEL COMPETE 147 km/735 hm in 5 Wochen, Zeit Mo–So [1.75, 3.0, 3.5, 2.25, 3.25, 3.5, 8.0] (25.3 h), Ausfälle 9 %, fährt 113 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20813069404]
- **Fitness steigt um # CTL** – Startwert 20813072471: PERFORMANCE, GRAN_FONDO GOOD_TIME 198 km/2178 hm in 4 Wochen, Zeit Mo–So [2.25, 2.25, 2.5, 1.75, 2.25, 4.5, 6.75] (22.3 h), Ausfälle 4 %, fährt 109 % der Dauer, pendelt 40 min, Reisewoche 2 [#20813072471]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20813064042: BEGINNER, ULTRA COMPETE 1057 km/26425 hm in 2 Wochen, Zeit Mo–So [1.25, 0.75, 1.75, 0.0, 0.5, 0.0, 1.0] (5.3 h), Ausfälle 11 %, fährt 104 % der Dauer, pendelt 80 min [#20813064042]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20813063290: BEGINNER, CRITERIUM GOOD_TIME 55 km/605 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 2.0] (3.5 h), Ausfälle 12 %, fährt 76 % der Dauer, pendelt 80 min, Schichtdienst [#20813063290]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20813109274: BEGINNER, ULTRA GOOD_TIME 1360 km/10880 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 1.25] (2.8 h), Ausfälle 19 %, fährt 110 % der Dauer, Rennen Woche 4, krank Woche 4 (7 Tage), Reisewoche 3 [#20813109274]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20813071106: AMBITIOUS, GRAVEL FINISH 58 km/870 hm in 4 Wochen, Zeit Mo–So [1.0, 1.25, 1.75, 1.75, 1.25, 4.25, 4.0] (15.3 h), Ausfälle 13 %, fährt 97 % der Dauer, krank Woche 1 (12 Tage), Reisewoche 1 [#20813071106]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20813062940: HOBBY, TIME_TRIAL FINISH 35 km/525 hm in 2 Wochen, Zeit Mo–So [0.75, 2.25, 0.75, 0.0, 2.25, 0.0, 2.0] (8.0 h), Ausfälle 10 %, fährt 91 % der Dauer, pendelt 80 min [#20813062940]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20813114067: BEGINNER, ROAD_RACE GOOD_TIME 183 km/2379 hm in 10 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.5, 0.0, 0.0, 2.0] (2.5 h), Ausfälle 5 %, fährt 123 % der Dauer, pendelt 30 min, Rennen Woche 3 [#20813114067]
