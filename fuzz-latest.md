# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1410 s (Startwert-Basis 20792 = 2026-12-05). 4 (0.0 %) mit harten Befunden, 76032 (76.0 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 4 | 0.0 % | 5 | Startwert 20792126557: Woche ab 2026-11-02: Frische bis -63 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 43229 | 43.2 % | 121719 | Startwert 20792063184: Woche ab 2026-11-09: Frische bis -36 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27475 | 27.5 % | 104697 | Startwert 20792067659: Woche ab 2026-11-16: geplant 86 TSS, 1.6-mal so viel wie zuletzt gefahren (55/Woche, beste Woche 74) |
| # × … – eintönig | 23844 | 23.8 % | 98994 | Startwert 20792062487: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 21226 | 21.2 % | 23031 | Startwert 20792062634: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4736 | 4.7 % | 29259 | Startwert 20792065049: 2026-11-09: harte Einheit (Schwelle 1 × 20) am Tag nach 330 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4157 | 4.2 % | 4157 | Startwert 20792062667: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3110 | 3.1 % | 5867 | Startwert 20792069228: Woche ab 2026-11-16: Fitness steigt um 10.9 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3034 | 3.0 % | 3034 | Startwert 20792063186: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2868 | 2.9 % | 2868 | Startwert 20792063184: Event-Tag: Frische -13 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2688 | 2.7 % | 2688 | Startwert 20792062799: Event-Tag: Frische -5 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2219 | 2.2 % | 2219 | Startwert 20792104076: Woche ab 2026-11-30: nach 7 Tagen Krankheit 405 min geplant, mehr als davor (314) |
| Erholungswoche direkt vor dem Tapering | 642 | 0.6 % | 642 | Startwert 20792064527: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 472 | 0.5 % | 472 | Startwert 20792081425: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 130 | 0.1 % | 130 | Startwert 20792077297: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20792126557: PERFORMANCE, ROAD_RACE COMPETE 91 km/1183 hm in 12 Wochen, Zeit Mo–So [3.25, 3.25, 3.25, 2.5, 2.25, 8.0, 8.0] (30.5 h), Ausfälle 23 %, fährt 93 % der Dauer, pendelt 50 min, Rennen Woche 12 [#20792126557]
- **Frische bis # TSB gefallen** – Startwert 20792063184: HOBBY, ROAD_RACE COMPETE 204 km/4488 hm in 2 Wochen, Zeit Mo–So [1.0, 0.75, 0.5, 1.25, 0.0, 1.25, 2.5] (7.3 h), Ausfälle 24 %, fährt 120 % der Dauer, pendelt 90 min [#20792063184]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20792067659: BEGINNER, ULTRA COMPETE 1047 km/17799 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0] (2.3 h), Ausfälle 8 %, fährt 88 % der Dauer [#20792067659]
- **# × … – eintönig** – Startwert 20792062487: HOBBY, ULTRA GOOD_TIME 1221 km/2442 hm in 2 Wochen, Zeit Mo–So [2.0, 1.5, 0.0, 2.0, 2.25, 1.0, 2.0] (10.8 h), Ausfälle 3 %, unter der Woche +30 %, fährt 89 % der Dauer, Schichtdienst [#20792062487]
- **# Belastungswochen am Stück** – Startwert 20792062634: HOBBY, ULTRA COMPETE 871 km/11323 hm in 6 Wochen, Zeit Mo–So [2.0, 0.5, 0.75, 0.75, 0.0, 1.25, 1.75] (7.0 h), Ausfälle 12 %, fährt 116 % der Dauer [#20792062634]
- **harte Einheit am Tag nach # min geplant** – Startwert 20792065049: AMBITIOUS, ULTRA FINISH 1310 km/22270 hm in 2 Wochen, Zeit Mo–So [1.25, 1.25, 2.5, 1.25, 2.0, 4.25, 4.75] (17.3 h), Ausfälle 12 %, fährt 78 % der Dauer, Schichtdienst [#20792065049]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20792062667: HOBBY, ROAD_RACE COMPETE 114 km/2622 hm in 5 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 1.0, 1.25, 0.0, 1.75] (5.3 h), Ausfälle 25 %, fährt 84 % der Dauer, Rennen Woche 2 [#20792062667]
- **Fitness steigt um # CTL** – Startwert 20792069228: HOBBY, ULTRA FINISH 667 km/12673 hm in 4 Wochen, Zeit Mo–So [2.0, 2.75, 2.75, 2.75, 2.25, 0.0, 1.0] (13.5 h), Ausfälle 4 %, fährt 121 % der Dauer, pendelt 90 min, Reisewoche 2 [#20792069228]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20792063186: HOBBY, ROAD_RACE GOOD_TIME 144 km/1296 hm in 5 Wochen, Zeit Mo–So [1.5, 0.0, 1.25, 2.75, 0.75, 1.0, 2.75] (10.0 h), Ausfälle 22 %, fährt 79 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 3 [#20792063186]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20792063184: HOBBY, ROAD_RACE COMPETE 204 km/4488 hm in 2 Wochen, Zeit Mo–So [1.0, 0.75, 0.5, 1.25, 0.0, 1.25, 2.5] (7.3 h), Ausfälle 24 %, fährt 120 % der Dauer, pendelt 90 min [#20792063184]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20792062799: HOBBY, CRITERIUM GOOD_TIME 54 km/486 hm in 2 Wochen, Zeit Mo–So [0.75, 2.0, 1.25, 1.25, 1.0, 3.25, 3.0] (12.5 h), Ausfälle 8 %, fährt 106 % der Dauer, pendelt 50 min [#20792062799]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20792104076: HOBBY, GRAN_FONDO FINISH 204 km/4080 hm in 5 Wochen, Zeit Mo–So [1.75, 1.25, 0.75, 1.5, 1.0, 2.0, 2.75] (11.0 h), Ausfälle 14 %, fährt 76 % der Dauer, krank Woche 4 (7 Tage), Schichtdienst [#20792104076]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20792064527: AMBITIOUS, ROAD_RACE GOOD_TIME 68 km/1224 hm in 4 Wochen, Zeit Mo–So [1.25, 0.75, 0.0, 1.75, 1.0, 2.75, 4.25] (11.8 h), Ausfälle 15 %, fährt 83 % der Dauer, krank Woche 1 (11 Tage) [#20792064527]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20792081425: BEGINNER, ROAD_RACE FINISH 151 km/2265 hm in 2 Wochen, Zeit Mo–So [1.0, 1.0, 1.25, 1.25, 1.5, 2.0, 1.5] (9.5 h), Ausfälle 22 %, fährt 118 % der Dauer, pendelt 80 min, Schichtdienst [#20792081425]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20792077297: AMBITIOUS, BIKEPACKING FINISH 1422 km/27018 hm in 9 Wochen, Zeit Mo–So [1.5, 1.0, 1.0, 2.5, 2.25, 2.5, 5.5] (16.3 h), Ausfälle 5 %, fährt 102 % der Dauer, pendelt 20 min, Rennen Woche 3 [#20792077297]
