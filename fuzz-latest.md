# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 958 s (Startwert-Basis 20805 = 2026-12-18). 6 (0.0 %) mit harten Befunden, 76071 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 7 | Startwert 20805101426: Woche ab 2026-11-02: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42902 | 42.9 % | 120269 | Startwert 20805062505: Woche ab 2026-11-09: Frische bis -36 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27401 | 27.4 % | 104362 | Startwert 20805063031: Woche ab 2026-11-16: geplant 107 TSS, 1.8-mal so viel wie zuletzt gefahren (60/Woche, beste Woche 91) |
| # × … – eintönig | 24691 | 24.7 % | 104929 | Startwert 20805062505: Woche ab 2026-11-09: 4 × "Grundlage 75 min" – eintönig |
| # Belastungswochen am Stück | 20994 | 21.0 % | 22762 | Startwert 20805062680: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4493 | 4.5 % | 27273 | Startwert 20805067487: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 210 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4013 | 4.0 % | 4013 | Startwert 20805065007: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3040 | 3.0 % | 5800 | Startwert 20805062558: Woche ab 2026-11-16: Fitness steigt um 9.7 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2994 | 3.0 % | 2994 | Startwert 20805062803: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2732 | 2.7 % | 2732 | Startwert 20805063172: Event-Tag: Frische -5 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2633 | 2.6 % | 2633 | Startwert 20805063917: Event-Tag: Frische 34 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2299 | 2.3 % | 2299 | Startwert 20805063483: Woche ab 2026-11-30: nach 7 Tagen Krankheit 170 min geplant, mehr als davor (109) |
| Erholungswoche direkt vor dem Tapering | 652 | 0.7 % | 652 | Startwert 20805063702: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 473 | 0.5 % | 473 | Startwert 20805076203: Event-Tag: Frische -16 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 122 | 0.1 % | 122 | Startwert 20805150289: Woche ab 2026-12-14: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20805101426: PERFORMANCE, ENDURANCE, Zeit Mo–So [3.0, 2.75, 3.0, 3.5, 3.25, 7.5, 8.0] (31.0 h), Ausfälle 14 %, fährt 82 % der Dauer, Urlaub Woche 9 (3 Wo.), Rennen Woche 15, krank Woche 8 (6 Tage) [#20805101426]
- **Frische bis # TSB gefallen** – Startwert 20805062505: PERFORMANCE, ROAD_RACE GOOD_TIME 146 km/3358 hm in 2 Wochen, Zeit Mo–So [2.5, 2.75, 2.5, 3.5, 1.5, 6.5, 3.25] (22.5 h), Ausfälle 13 %, fährt 126 % der Dauer, pendelt 30 min [#20805062505]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20805063031: BEGINNER, GRAVEL GOOD_TIME 141 km/1974 hm in 3 Wochen, Zeit Mo–So [0.0, 0.0, 1.75, 1.0, 0.0, 0.0, 0.75] (3.5 h), Ausfälle 20 %, fährt 88 % der Dauer [#20805063031]
- **# × … – eintönig** – Startwert 20805062505: PERFORMANCE, ROAD_RACE GOOD_TIME 146 km/3358 hm in 2 Wochen, Zeit Mo–So [2.5, 2.75, 2.5, 3.5, 1.5, 6.5, 3.25] (22.5 h), Ausfälle 13 %, fährt 126 % der Dauer, pendelt 30 min [#20805062505]
- **# Belastungswochen am Stück** – Startwert 20805062680: BEGINNER, ROAD_RACE FINISH 215 km/2365 hm in 6 Wochen, Zeit Mo–So [0.75, 0.75, 1.25, 0.75, 1.25, 3.5, 3.25] (11.5 h), Ausfälle 11 %, fährt 79 % der Dauer, pendelt 90 min, Schichtdienst [#20805062680]
- **harte Einheit am Tag nach # min geplant** – Startwert 20805067487: PERFORMANCE, ULTRA GOOD_TIME 969 km/15504 hm in 2 Wochen, Zeit Mo–So [2.25, 0.0, 0.0, 4.0, 4.75, 3.0, 3.75] (17.8 h), Ausfälle 21 %, fährt 82 % der Dauer, pendelt 90 min, Schichtdienst [#20805067487]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20805065007: HOBBY, CRITERIUM FINISH 39 km/546 hm in 5 Wochen, Zeit Mo–So [1.0, 1.25, 1.0, 2.0, 1.5, 3.5, 2.25] (12.5 h), Ausfälle 12 %, unter der Woche +43 %, fährt 80 % der Dauer, pendelt 90 min, Rennen Woche 2 [#20805065007]
- **Fitness steigt um # CTL** – Startwert 20805062558: PERFORMANCE, BIKEPACKING GOOD_TIME 393 km/9039 hm in 4 Wochen, Zeit Mo–So [1.5, 2.25, 2.5, 2.5, 2.0, 5.0, 7.5] (23.3 h), Ausfälle 10 %, fährt 111 % der Dauer [#20805062558]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20805062803: BEGINNER, GRAN_FONDO COMPETE 139 km/2224 hm in 5 Wochen, Zeit Mo–So [1.5, 0.75, 1.0, 1.0, 1.0, 3.0, 1.25] (9.5 h), Ausfälle 1 %, fährt 121 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20805062803]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20805063172: BEGINNER, CRITERIUM COMPETE 60 km/480 hm in 2 Wochen, Zeit Mo–So [0.75, 0.5, 0.0, 0.0, 0.0, 0.0, 1.5] (2.8 h), Ausfälle 0 %, fährt 83 % der Dauer, pendelt 70 min [#20805063172]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20805063917: PERFORMANCE, TIME_TRIAL GOOD_TIME 16 km/96 hm in 2 Wochen, Zeit Mo–So [3.25, 3.5, 1.75, 1.5, 2.0, 2.75, 4.5] (19.3 h), Ausfälle 2 %, unter der Woche +35 %, fährt 85 % der Dauer [#20805063917]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20805063483: BEGINNER, ULTRA FINISH 1162 km/19754 hm in 5 Wochen, Zeit Mo–So [1.75, 0.0, 1.5, 0.0, 0.25, 1.25, 0.0] (4.8 h), Ausfälle 21 %, unter der Woche +36 %, fährt 91 % der Dauer, krank Woche 4 (7 Tage), Reisewoche 1 [#20805063483]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20805063702: PERFORMANCE, CRITERIUM FINISH 52 km/780 hm in 4 Wochen, Zeit Mo–So [2.5, 0.0, 2.0, 0.75, 1.75, 6.5, 2.0] (15.5 h), Ausfälle 19 %, unter der Woche +28 %, fährt 103 % der Dauer, Rennen Woche 2, krank Woche 1 (12 Tage) [#20805063702]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20805076203: BEGINNER, CRITERIUM FINISH 64 km/192 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.5, 0.0, 1.0, 0.75, 0.5] (3.8 h), Ausfälle 10 %, fährt 115 % der Dauer, pendelt 90 min [#20805076203]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20805150289: BEGINNER, TIME_TRIAL COMPETE 31 km/341 hm in 11 Wochen, Zeit Mo–So [0.0, 1.75, 1.5, 0.0, 0.0, 1.5, 1.25] (6.0 h), Ausfälle 8 %, unter der Woche +59 %, fährt 122 % der Dauer, pendelt 30 min, Rennen Woche 5, krank Woche 3 (8 Tage) [#20805150289]
