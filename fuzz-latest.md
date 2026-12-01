# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

78800 zufällige Fahrer in 1508 s (Startwert-Basis 20788 = 2026-12-01). 5 (0.0 %) mit harten Befunden, 59811 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 6 | Startwert 20788073349: Woche ab 2026-12-28: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 33684 | 42.7 % | 94226 | Startwert 20788066921: Woche ab 2026-11-02: Frische bis -42 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 21692 | 27.5 % | 82711 | Startwert 20788080679: Woche ab 2026-11-16: geplant 114 TSS, 2.0-mal so viel wie zuletzt gefahren (58/Woche, beste Woche 98) |
| # × … – eintönig | 19181 | 24.3 % | 81239 | Startwert 20788062476: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 16387 | 20.8 % | 17791 | Startwert 20788062377: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3568 | 4.5 % | 21270 | Startwert 20788062476: 2026-11-09: harte Einheit (VO2max 5 × 4) am Tag nach 210 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3163 | 4.0 % | 3163 | Startwert 20788062529: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2390 | 3.0 % | 2390 | Startwert 20788062529: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2335 | 3.0 % | 4401 | Startwert 20788096393: Woche ab 2026-11-16: Fitness steigt um 8.6 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2137 | 2.7 % | 2137 | Startwert 20788063637: Event-Tag: Frische -12 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2072 | 2.6 % | 2072 | Startwert 20788063686: Event-Tag: Frische -7 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1820 | 2.3 % | 1820 | Startwert 20788120438: Woche ab 2026-11-30: nach 7 Tagen Krankheit 165 min geplant, mehr als davor (127) |
| Erholungswoche direkt vor dem Tapering | 541 | 0.7 % | 541 | Startwert 20788081566: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 394 | 0.5 % | 394 | Startwert 20788075840: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 114 | 0.1 % | 114 | Startwert 20788130243: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20788073349: PERFORMANCE, BIKEPACKING COMPETE 1046 km/27196 hm in 21 Wochen, Zeit Mo–So [2.5, 3.0, 1.5, 2.75, 2.75, 6.0, 5.75] (24.3 h), Ausfälle 3 %, unter der Woche +27 %, fährt 105 % der Dauer [#20788073349]
- **Frische bis # TSB gefallen** – Startwert 20788066921: PERFORMANCE, BIKEPACKING FINISH 715 km/6435 hm in 2 Wochen, Zeit Mo–So [2.5, 3.5, 1.75, 3.0, 3.0, 6.0, 4.5] (24.3 h), Ausfälle 14 %, fährt 76 % der Dauer [#20788066921]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20788080679: BEGINNER, ULTRA FINISH 543 km/12489 hm in 2 Wochen, Zeit Mo–So [1.5, 0.5, 0.0, 0.0, 1.0, 1.25, 0.75] (5.0 h), Ausfälle 11 %, fährt 100 % der Dauer [#20788080679]
- **# × … – eintönig** – Startwert 20788062476: HOBBY, ROAD_RACE COMPETE 105 km/1785 hm in 2 Wochen, Zeit Mo–So [2.0, 2.0, 1.75, 1.25, 1.5, 1.75, 4.25] (14.5 h), Ausfälle 16 %, fährt 79 % der Dauer, pendelt 70 min, Schichtdienst [#20788062476]
- **# Belastungswochen am Stück** – Startwert 20788062377: HOBBY, ROAD_RACE FINISH 94 km/1034 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 2.5] (5.5 h), Ausfälle 7 %, fährt 96 % der Dauer, pendelt 20 min [#20788062377]
- **harte Einheit am Tag nach # min geplant** – Startwert 20788062476: HOBBY, ROAD_RACE COMPETE 105 km/1785 hm in 2 Wochen, Zeit Mo–So [2.0, 2.0, 1.75, 1.25, 1.5, 1.75, 4.25] (14.5 h), Ausfälle 16 %, fährt 79 % der Dauer, pendelt 70 min, Schichtdienst [#20788062476]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20788062529: HOBBY, ULTRA COMPETE 1174 km/16436 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.25, 1.5] (5.8 h), Ausfälle 11 %, fährt 77 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 2 [#20788062529]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20788062529: HOBBY, ULTRA COMPETE 1174 km/16436 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.25, 1.5] (5.8 h), Ausfälle 11 %, fährt 77 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 2 [#20788062529]
- **Fitness steigt um # CTL** – Startwert 20788096393: BEGINNER, ULTRA COMPETE 652 km/14344 hm in 4 Wochen, Zeit Mo–So [1.0, 1.25, 0.75, 1.5, 1.5, 2.0, 3.5] (11.5 h), Ausfälle 2 %, unter der Woche +58 %, fährt 128 % der Dauer, pendelt 50 min, krank Woche 4 (18 Tage) [#20788096393]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20788063637: HOBBY, BIKEPACKING COMPETE 257 km/2313 hm in 2 Wochen, Zeit Mo–So [2.0, 1.75, 0.0, 0.0, 2.25, 0.0, 0.0] (6.0 h), Ausfälle 23 %, fährt 92 % der Dauer, pendelt 90 min [#20788063637]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20788063686: HOBBY, ROAD_RACE GOOD_TIME 151 km/453 hm in 2 Wochen, Zeit Mo–So [0.0, 0.5, 0.0, 1.25, 0.0, 1.25, 3.5] (6.5 h), Ausfälle 25 %, fährt 77 % der Dauer, pendelt 80 min [#20788063686]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20788120438: BEGINNER, GRAN_FONDO GOOD_TIME 107 km/2247 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.0, 3.25] (5.3 h), Ausfälle 2 %, fährt 127 % der Dauer, krank Woche 4 (7 Tage), Reisewoche 3 [#20788120438]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20788081566: BEGINNER, TIME_TRIAL GOOD_TIME 17 km/425 hm in 4 Wochen, Zeit Mo–So [1.25, 1.0, 1.25, 1.25, 0.0, 0.0, 0.75] (5.5 h), Ausfälle 3 %, fährt 99 % der Dauer, krank Woche 1 (13 Tage), Schichtdienst [#20788081566]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20788075840: BEGINNER, ROAD_RACE FINISH 149 km/1192 hm in 2 Wochen, Zeit Mo–So [1.25, 0.75, 0.75, 0.0, 0.0, 0.0, 0.0] (2.8 h), Ausfälle 13 %, unter der Woche +20 %, fährt 103 % der Dauer, pendelt 90 min [#20788075840]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20788130243: AMBITIOUS, BIKEPACKING FINISH 481 km/5291 hm in 10 Wochen, Zeit Mo–So [0.5, 2.0, 0.75, 2.25, 2.75, 1.0, 1.75] (11.0 h), Ausfälle 16 %, fährt 122 % der Dauer, Reisewoche 1 [#20788130243]
