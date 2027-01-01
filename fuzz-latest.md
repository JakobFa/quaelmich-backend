# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

75200 zufällige Fahrer in 1502 s (Startwert-Basis 20819 = 2027-01-01). 2 (0.0 %) mit harten Befunden, 57359 (76.3 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 2 | 0.0 % | 2 | Startwert 20819110635: Woche ab 2027-03-29: Frische bis -62 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 32360 | 43.0 % | 90766 | Startwert 20819063625: Woche ab 2026-11-09: Frische bis -42 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 20643 | 27.5 % | 79667 | Startwert 20819065728: Woche ab 2026-11-16: geplant 307 TSS, 1.6-mal so viel wie zuletzt gefahren (187/Woche, beste Woche 245) |
| # × … – eintönig | 18492 | 24.6 % | 77476 | Startwert 20819063475: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 15842 | 21.1 % | 17155 | Startwert 20819062917: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3419 | 4.5 % | 21083 | Startwert 20819062809: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 285 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 2936 | 3.9 % | 2936 | Startwert 20819063259: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2334 | 3.1 % | 4347 | Startwert 20819062880: Woche ab 2026-11-16: Fitness steigt um 8.0 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2319 | 3.1 % | 2319 | Startwert 20819072171: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2085 | 2.8 % | 2085 | Startwert 20819063799: Event-Tag: Frische 36 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2034 | 2.7 % | 2034 | Startwert 20819062957: Event-Tag: Frische 31 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1676 | 2.2 % | 1676 | Startwert 20819063098: Woche ab 2026-12-07: nach 13 Tagen Krankheit 425 min geplant, mehr als davor (343) |
| Erholungswoche direkt vor dem Tapering | 486 | 0.6 % | 486 | Startwert 20819072229: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 359 | 0.5 % | 359 | Startwert 20819089483: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 96 | 0.1 % | 96 | Startwert 20819084332: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20819110635: PERFORMANCE, BIKEPACKING COMPETE 1195 km/25095 hm in 25 Wochen, Zeit Mo–So [0.0, 0.0, 2.25, 2.75, 2.75, 5.75, 5.5] (19.0 h), Ausfälle 16 %, fährt 109 % der Dauer [#20819110635]
- **Frische bis # TSB gefallen** – Startwert 20819063625: PERFORMANCE, ULTRA COMPETE 1204 km/18060 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.25, 6.0] (10.3 h), Ausfälle 8 %, fährt 128 % der Dauer, pendelt 70 min, Schichtdienst [#20819063625]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20819065728: PERFORMANCE, BIKEPACKING GOOD_TIME 401 km/3609 hm in 3 Wochen, Zeit Mo–So [0.0, 0.0, 0.75, 0.0, 1.5, 4.25, 7.0] (13.5 h), Ausfälle 21 %, fährt 81 % der Dauer, Rennen Woche 3 [#20819065728]
- **# × … – eintönig** – Startwert 20819063475: PERFORMANCE, ROAD_RACE COMPETE 113 km/2938 hm in 2 Wochen, Zeit Mo–So [2.0, 2.75, 3.25, 2.5, 2.5, 4.0, 3.25] (20.3 h), Ausfälle 10 %, fährt 92 % der Dauer [#20819063475]
- **# Belastungswochen am Stück** – Startwert 20819062917: PERFORMANCE, ROAD_RACE GOOD_TIME 206 km/1030 hm in 6 Wochen, Zeit Mo–So [5.0, 2.25, 0.0, 0.0, 4.0, 0.0, 0.0] (11.3 h), Ausfälle 7 %, fährt 88 % der Dauer, Schichtdienst [#20819062917]
- **harte Einheit am Tag nach # min geplant** – Startwert 20819062809: PERFORMANCE, BIKEPACKING GOOD_TIME 1246 km/8722 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 0.0, 0.0, 0.0, 3.25, 4.75] (9.0 h), Ausfälle 3 %, fährt 116 % der Dauer, pendelt 80 min [#20819062809]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20819063259: PERFORMANCE, ROAD_RACE GOOD_TIME 203 km/4466 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.5, 4.75] (11.3 h), Ausfälle 17 %, fährt 116 % der Dauer, Rennen Woche 2, Reisewoche 2, Schichtdienst [#20819063259]
- **Fitness steigt um # CTL** – Startwert 20819062880: PERFORMANCE, ULTRA FINISH 693 km/13167 hm in 4 Wochen, Zeit Mo–So [3.25, 3.25, 3.25, 2.25, 2.5, 8.0, 6.75] (29.3 h), Ausfälle 16 %, fährt 118 % der Dauer, pendelt 30 min, Rennen Woche 4 [#20819062880]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20819072171: PERFORMANCE, GRAN_FONDO COMPETE 130 km/2600 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 2.25, 1.75, 2.5, 6.75, 5.25] (18.5 h), Ausfälle 2 %, fährt 93 % der Dauer, pendelt 70 min, Urlaub Woche 2 (1 Wo.) [#20819072171]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20819063799: PERFORMANCE, TIME_TRIAL COMPETE 30 km/450 hm in 2 Wochen, Zeit Mo–So [2.25, 2.25, 3.25, 3.5, 3.5, 5.5, 5.75] (26.0 h), Ausfälle 16 %, fährt 77 % der Dauer, pendelt 60 min [#20819063799]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20819062957: PERFORMANCE, ULTRA GOOD_TIME 420 km/7140 hm in 2 Wochen, Zeit Mo–So [2.5, 3.0, 3.25, 1.75, 1.75, 5.0, 7.0] (24.3 h), Ausfälle 24 %, fährt 91 % der Dauer [#20819062957]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20819063098: PERFORMANCE, GRAN_FONDO GOOD_TIME 214 km/5350 hm in 6 Wochen, Zeit Mo–So [3.75, 2.0, 0.0, 0.0, 1.75, 3.5, 1.75] (12.8 h), Ausfälle 15 %, fährt 95 % der Dauer, pendelt 20 min, Urlaub Woche 3 (1 Wo.), krank Woche 4 (13 Tage), Reisewoche 3 [#20819063098]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20819072229: PERFORMANCE, CRITERIUM COMPETE 30 km/780 hm in 4 Wochen, Zeit Mo–So [2.5, 0.0, 1.5, 3.25, 0.0, 1.75, 3.0] (12.0 h), Ausfälle 7 %, fährt 97 % der Dauer, Rennen Woche 2, krank Woche 1 (11 Tage) [#20819072229]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20819089483: AMBITIOUS, GRAVEL FINISH 76 km/1672 hm in 2 Wochen, Zeit Mo–So [0.75, 2.0, 0.5, 1.5, 1.5, 2.75, 4.0] (13.0 h), Ausfälle 3 %, fährt 124 % der Dauer, pendelt 70 min [#20819089483]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20819084332: PERFORMANCE, GRAN_FONDO GOOD_TIME 171 km/513 hm in 10 Wochen, Zeit Mo–So [0.0, 2.25, 2.5, 0.0, 1.25, 2.75, 3.5] (12.3 h), Ausfälle 24 %, fährt 92 % der Dauer, pendelt 20 min, Rennen Woche 3, krank Woche 1 (7 Tage) [#20819084332]
