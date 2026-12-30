# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1298 s (Startwert-Basis 20817 = 2026-12-30). 5 (0.0 %) mit harten Befunden, 75737 (75.7 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20817148622: Woche ab 2027-03-01: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42618 | 42.6 % | 120039 | Startwert 20817065262: Woche ab 2026-11-09: Frische bis -38 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27261 | 27.3 % | 103554 | Startwert 20817063989: Woche ab 2026-11-16: geplant 209 TSS, 3.4-mal so viel wie zuletzt gefahren (61/Woche, beste Woche 175) |
| # × … – eintönig | 24926 | 24.9 % | 105340 | Startwert 20817062534: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 20709 | 20.7 % | 22527 | Startwert 20817062571: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4413 | 4.4 % | 26429 | Startwert 20817079938: 2026-11-09: harte Einheit (Schwelle 1 × 20) am Tag nach 300 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3987 | 4.0 % | 3987 | Startwert 20817062497: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2964 | 3.0 % | 2964 | Startwert 20817064969: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2907 | 2.9 % | 5573 | Startwert 20817064649: Woche ab 2026-11-16: Fitness steigt um 9.3 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2683 | 2.7 % | 2683 | Startwert 20817065262: Event-Tag: Frische -10 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2671 | 2.7 % | 2671 | Startwert 20817067557: Event-Tag: Frische -8 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2257 | 2.3 % | 2257 | Startwert 20817147836: Woche ab 2026-11-30: nach 7 Tagen Krankheit 620 min geplant, mehr als davor (508) |
| Erholungswoche direkt vor dem Tapering | 598 | 0.6 % | 598 | Startwert 20817063828: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 518 | 0.5 % | 518 | Startwert 20817069973: Event-Tag: Frische -15 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 114 | 0.1 % | 114 | Startwert 20817145883: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20817148622: PERFORMANCE, BIKEPACKING COMPETE 728 km/5096 hm in 22 Wochen, Zeit Mo–So [1.75, 2.0, 2.25, 2.25, 3.0, 8.0, 5.25] (24.5 h), Ausfälle 15 %, fährt 110 % der Dauer, Reisewoche 2 [#20817148622]
- **Frische bis # TSB gefallen** – Startwert 20817065262: HOBBY, ULTRA GOOD_TIME 1113 km/7791 hm in 2 Wochen, Zeit Mo–So [0.5, 1.0, 0.0, 0.75, 0.75, 3.75, 3.75] (10.5 h), Ausfälle 4 %, fährt 95 % der Dauer, pendelt 80 min, Schichtdienst [#20817065262]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20817063989: HOBBY, GRAVEL GOOD_TIME 220 km/880 hm in 3 Wochen, Zeit Mo–So [0.5, 0.0, 0.75, 0.0, 0.5, 2.5, 2.5] (6.8 h), Ausfälle 3 %, unter der Woche +37 %, fährt 129 % der Dauer [#20817063989]
- **# × … – eintönig** – Startwert 20817062534: BEGINNER, ROAD_RACE FINISH 84 km/1008 hm in 2 Wochen, Zeit Mo–So [1.25, 0.75, 1.5, 1.25, 0.75, 2.0, 1.75] (9.3 h), Ausfälle 16 %, unter der Woche +21 %, fährt 81 % der Dauer, pendelt 40 min, Schichtdienst [#20817062534]
- **# Belastungswochen am Stück** – Startwert 20817062571: BEGINNER, GRAN_FONDO GOOD_TIME 97 km/1746 hm in 6 Wochen, Zeit Mo–So [0.5, 1.0, 1.5, 1.0, 1.5, 3.0, 2.5] (11.0 h), Ausfälle 23 %, fährt 127 % der Dauer [#20817062571]
- **harte Einheit am Tag nach # min geplant** – Startwert 20817079938: AMBITIOUS, BIKEPACKING FINISH 298 km/4172 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 0.0, 1.25, 2.0, 3.25, 4.25] (14.0 h), Ausfälle 10 %, fährt 92 % der Dauer, pendelt 80 min, Schichtdienst [#20817079938]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20817062497: BEGINNER, TIME_TRIAL FINISH 25 km/300 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 0.0] (1.5 h), Ausfälle 3 %, fährt 102 % der Dauer, pendelt 80 min, Rennen Woche 2 [#20817062497]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20817064969: BEGINNER, BIKEPACKING GOOD_TIME 1221 km/10989 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.25, 1.5, 0.0, 0.75, 0.0] (2.5 h), Ausfälle 13 %, fährt 92 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 4, krank Woche 2 (20 Tage), Reisewoche 2 [#20817064969]
- **Fitness steigt um # CTL** – Startwert 20817064649: HOBBY, BIKEPACKING FINISH 402 km/8844 hm in 4 Wochen, Zeit Mo–So [1.5, 1.75, 1.25, 1.75, 1.75, 3.5, 2.25] (13.8 h), Ausfälle 3 %, fährt 114 % der Dauer, pendelt 90 min, Schichtdienst [#20817064649]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20817065262: HOBBY, ULTRA GOOD_TIME 1113 km/7791 hm in 2 Wochen, Zeit Mo–So [0.5, 1.0, 0.0, 0.75, 0.75, 3.75, 3.75] (10.5 h), Ausfälle 4 %, fährt 95 % der Dauer, pendelt 80 min, Schichtdienst [#20817065262]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20817067557: HOBBY, BIKEPACKING COMPETE 1101 km/15414 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 1.5, 0.5, 1.5, 2.25, 0.0] (6.8 h), Ausfälle 22 %, fährt 112 % der Dauer, pendelt 90 min, Schichtdienst [#20817067557]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20817147836: AMBITIOUS, BIKEPACKING FINISH 569 km/1707 hm in 5 Wochen, Zeit Mo–So [2.25, 2.5, 1.5, 2.25, 2.0, 3.75, 5.5] (19.8 h), Ausfälle 17 %, fährt 94 % der Dauer, pendelt 50 min, krank Woche 4 (7 Tage), Reisewoche 1, Schichtdienst [#20817147836]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20817063828: BEGINNER, BIKEPACKING COMPETE 1533 km/30660 hm in 4 Wochen, Zeit Mo–So [0.5, 1.0, 0.75, 0.0, 0.5, 2.0, 2.5] (7.3 h), Ausfälle 17 %, fährt 116 % der Dauer, krank Woche 1 (13 Tage) [#20817063828]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20817069973: BEGINNER, ROAD_RACE FINISH 188 km/1880 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 0.0, 0.25, 1.25, 2.25, 1.25] (6.0 h), Ausfälle 21 %, fährt 125 % der Dauer, pendelt 80 min [#20817069973]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20817145883: PERFORMANCE, GRAN_FONDO FINISH 241 km/1687 hm in 10 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 7.0] (10.0 h), Ausfälle 19 %, fährt 93 % der Dauer, pendelt 20 min, krank Woche 8 (18 Tage), Reisewoche 1 [#20817145883]
