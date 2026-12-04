# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1325 s (Startwert-Basis 20791 = 2026-12-04). 3 (0.0 %) mit harten Befunden, 75788 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 3 | 0.0 % | 3 | Startwert 20791084037: Woche ab 2026-12-14: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42881 | 42.9 % | 120093 | Startwert 20791065050: Woche ab 2026-11-02: Frische bis -41 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27120 | 27.1 % | 104324 | Startwert 20791092816: Woche ab 2026-11-16: geplant 101 TSS, 1.6-mal so viel wie zuletzt gefahren (62/Woche, beste Woche 91) |
| # × … – eintönig | 24730 | 24.7 % | 104002 | Startwert 20791062939: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20762 | 20.8 % | 22416 | Startwert 20791062417: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4353 | 4.4 % | 26192 | Startwert 20791071450: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4019 | 4.0 % | 4019 | Startwert 20791065365: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2990 | 3.0 % | 2990 | Startwert 20791068036: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2857 | 2.9 % | 5475 | Startwert 20791069382: Woche ab 2026-11-16: Fitness steigt um 9.1 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2658 | 2.7 % | 2658 | Startwert 20791063123: Event-Tag: Frische -9 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2611 | 2.6 % | 2611 | Startwert 20791062423: Event-Tag: Frische -9 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2249 | 2.2 % | 2249 | Startwert 20791100947: Woche ab 2026-12-07: nach 9 Tagen Krankheit 115 min geplant, mehr als davor (105) |
| Erholungswoche direkt vor dem Tapering | 658 | 0.7 % | 658 | Startwert 20791062531: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 513 | 0.5 % | 513 | Startwert 20791093422: Event-Tag: Frische -16 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 111 | 0.1 % | 111 | Startwert 20791120416: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20791084037: PERFORMANCE, ULTRA GOOD_TIME 1285 km/20560 hm in 31 Wochen, Zeit Mo–So [3.25, 2.0, 2.25, 3.25, 2.75, 6.75, 6.25] (26.5 h), Ausfälle 23 %, fährt 107 % der Dauer [#20791084037]
- **Frische bis # TSB gefallen** – Startwert 20791065050: PERFORMANCE, TIME_TRIAL GOOD_TIME 40 km/1040 hm in 2 Wochen, Zeit Mo–So [1.5, 2.75, 2.75, 3.25, 3.0, 5.75, 5.0] (24.0 h), Ausfälle 19 %, unter der Woche +58 %, fährt 111 % der Dauer, Schichtdienst [#20791065050]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20791092816: BEGINNER, GRAVEL COMPETE 224 km/1568 hm in 2 Wochen, Zeit Mo–So [1.5, 0.0, 0.0, 0.0, 0.75, 0.0, 0.0] (2.3 h), Ausfälle 23 %, fährt 116 % der Dauer [#20791092816]
- **# × … – eintönig** – Startwert 20791062939: AMBITIOUS, CRITERIUM COMPETE 44 km/308 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 1.75, 0.0, 1.0, 2.75, 5.0] (13.8 h), Ausfälle 6 %, fährt 126 % der Dauer [#20791062939]
- **# Belastungswochen am Stück** – Startwert 20791062417: HOBBY, CRITERIUM FINISH 41 km/533 hm in 6 Wochen, Zeit Mo–So [1.25, 1.0, 1.5, 1.25, 1.0, 4.25, 2.25] (12.5 h), Ausfälle 3 %, fährt 88 % der Dauer, pendelt 30 min, Rennen Woche 5 [#20791062417]
- **harte Einheit am Tag nach # min geplant** – Startwert 20791071450: PERFORMANCE, ULTRA GOOD_TIME 1112 km/14456 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.0, 1.25, 3.5, 6.0] (12.5 h), Ausfälle 17 %, fährt 94 % der Dauer [#20791071450]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20791065365: AMBITIOUS, BIKEPACKING FINISH 273 km/5187 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.75, 3.75] (7.5 h), Ausfälle 19 %, fährt 113 % der Dauer, Rennen Woche 2, krank Woche 4 (19 Tage) [#20791065365]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20791068036: HOBBY, GRAN_FONDO GOOD_TIME 93 km/1860 hm in 5 Wochen, Zeit Mo–So [2.25, 2.0, 1.5, 2.25, 0.5, 0.0, 1.75] (10.3 h), Ausfälle 14 %, unter der Woche +32 %, fährt 88 % der Dauer, Urlaub Woche 2 (1 Wo.), krank Woche 1 (9 Tage) [#20791068036]
- **Fitness steigt um # CTL** – Startwert 20791069382: AMBITIOUS, BIKEPACKING COMPETE 1255 km/31375 hm in 4 Wochen, Zeit Mo–So [2.0, 1.5, 1.75, 2.25, 1.25, 4.25, 4.5] (17.5 h), Ausfälle 8 %, fährt 110 % der Dauer, pendelt 40 min [#20791069382]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20791063123: HOBBY, CRITERIUM COMPETE 68 km/816 hm in 2 Wochen, Zeit Mo–So [0.0, 0.75, 0.0, 0.0, 1.0, 1.25, 0.75] (3.8 h), Ausfälle 16 %, fährt 122 % der Dauer, pendelt 80 min [#20791063123]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20791062423: HOBBY, ROAD_RACE GOOD_TIME 88 km/528 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 0.0, 2.25, 0.0, 0.0, 0.5] (4.0 h), Ausfälle 8 %, fährt 129 % der Dauer, pendelt 90 min [#20791062423]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20791100947: BEGINNER, GRAN_FONDO GOOD_TIME 98 km/392 hm in 5 Wochen, Zeit Mo–So [0.0, 1.25, 0.25, 1.5, 1.5, 0.0, 0.0] (4.5 h), Ausfälle 4 %, fährt 118 % der Dauer, Rennen Woche 5, krank Woche 4 (9 Tage), Reisewoche 3 [#20791100947]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20791062531: AMBITIOUS, GRAVEL COMPETE 172 km/688 hm in 4 Wochen, Zeit Mo–So [1.25, 1.5, 1.25, 2.25, 1.5, 4.5, 4.0] (16.3 h), Ausfälle 21 %, fährt 102 % der Dauer, krank Woche 1 (12 Tage) [#20791062531]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20791093422: HOBBY, GRAN_FONDO FINISH 120 km/600 hm in 2 Wochen, Zeit Mo–So [1.5, 1.0, 1.5, 1.5, 1.75, 1.75, 3.0] (12.0 h), Ausfälle 17 %, fährt 129 % der Dauer, pendelt 90 min [#20791093422]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20791120416: BEGINNER, GRAN_FONDO FINISH 110 km/2750 hm in 10 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.75, 1.25] (3.0 h), Ausfälle 1 %, fährt 116 % der Dauer, pendelt 50 min, Rennen Woche 3 [#20791120416]
