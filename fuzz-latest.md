# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

89600 zufällige Fahrer in 1503 s (Startwert-Basis 20787 = 2026-11-30). 8 (0.0 %) mit harten Befunden, 68112 (76.0 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 8 | 0.0 % | 9 | Startwert 20787084037: Woche ab 2026-12-21: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 38136 | 42.6 % | 107089 | Startwert 20787062608: Woche ab 2026-11-09: Frische bis -37 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 24411 | 27.2 % | 92302 | Startwert 20787065062: Woche ab 2026-11-16: geplant 196 TSS, 1.6-mal so viel wie zuletzt gefahren (125/Woche, beste Woche 175) |
| # × … – eintönig | 22704 | 25.3 % | 97781 | Startwert 20787062446: Woche ab 2026-11-02: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 18453 | 20.6 % | 20007 | Startwert 20787062644: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3849 | 4.3 % | 23516 | Startwert 20787064676: 2026-11-05: harte Einheit (Schwelle 3 × 18) am Tag nach 195 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3631 | 4.1 % | 3631 | Startwert 20787062392: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2757 | 3.1 % | 2757 | Startwert 20787063905: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2585 | 2.9 % | 4898 | Startwert 20787062598: Woche ab 2026-11-16: Fitness steigt um 8.9 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2397 | 2.7 % | 2397 | Startwert 20787065263: Event-Tag: Frische -6 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2341 | 2.6 % | 2341 | Startwert 20787063743: Event-Tag: Frische 27 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2071 | 2.3 % | 2071 | Startwert 20787133482: Woche ab 2026-12-07: nach 12 Tagen Krankheit 94 min geplant, mehr als davor (92) |
| Erholungswoche direkt vor dem Tapering | 580 | 0.6 % | 580 | Startwert 20787063207: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 458 | 0.5 % | 458 | Startwert 20787071298: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 98 | 0.1 % | 98 | Startwert 20787096533: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20787084037: PERFORMANCE, ULTRA COMPETE 948 km/21804 hm in 19 Wochen, Zeit Mo–So [1.5, 1.75, 2.0, 3.25, 2.75, 6.25, 8.0] (25.5 h), Ausfälle 3 %, fährt 91 % der Dauer, pendelt 50 min, Schichtdienst [#20787084037]
- **Frische bis # TSB gefallen** – Startwert 20787062608: AMBITIOUS, GRAN_FONDO COMPETE 131 km/1572 hm in 2 Wochen, Zeit Mo–So [1.75, 2.0, 0.0, 1.25, 0.0, 3.5, 4.5] (13.0 h), Ausfälle 6 %, fährt 118 % der Dauer [#20787062608]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20787065062: BEGINNER, ULTRA FINISH 1182 km/5910 hm in 3 Wochen, Zeit Mo–So [0.0, 1.0, 0.5, 1.0, 0.5, 1.25, 2.5] (6.8 h), Ausfälle 1 %, fährt 81 % der Dauer, krank Woche 1 (4 Tage) [#20787065062]
- **# × … – eintönig** – Startwert 20787062446: AMBITIOUS, BIKEPACKING FINISH 1471 km/22065 hm in 2 Wochen, Zeit Mo–So [1.5, 0.75, 0.0, 0.5, 0.75, 2.5, 0.5] (6.5 h), Ausfälle 0 %, fährt 89 % der Dauer, pendelt 50 min [#20787062446]
- **# Belastungswochen am Stück** – Startwert 20787062644: AMBITIOUS, ROAD_RACE GOOD_TIME 77 km/1463 hm in 6 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.0, 3.5, 2.25, 0.0] (7.5 h), Ausfälle 8 %, unter der Woche +28 %, fährt 80 % der Dauer [#20787062644]
- **harte Einheit am Tag nach # min geplant** – Startwert 20787064676: PERFORMANCE, ULTRA GOOD_TIME 942 km/22608 hm in 2 Wochen, Zeit Mo–So [2.25, 2.5, 3.5, 3.5, 1.5, 3.75, 4.5] (21.5 h), Ausfälle 9 %, fährt 108 % der Dauer, pendelt 60 min, Schichtdienst [#20787064676]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20787062392: AMBITIOUS, BIKEPACKING COMPETE 758 km/1516 hm in 5 Wochen, Zeit Mo–So [0.0, 3.5, 0.0, 0.0, 0.0, 0.0, 0.0] (3.5 h), Ausfälle 25 %, fährt 82 % der Dauer, Rennen Woche 2 [#20787062392]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20787063905: PERFORMANCE, ROAD_RACE COMPETE 183 km/4209 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 5.0, 6.5] (11.5 h), Ausfälle 22 %, fährt 101 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20787063905]
- **Fitness steigt um # CTL** – Startwert 20787062598: AMBITIOUS, GRAN_FONDO GOOD_TIME 159 km/2862 hm in 4 Wochen, Zeit Mo–So [2.25, 1.0, 1.75, 2.0, 1.5, 3.25, 4.75] (16.5 h), Ausfälle 4 %, fährt 121 % der Dauer, krank Woche 4 (18 Tage) [#20787062598]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20787065263: BEGINNER, ROAD_RACE GOOD_TIME 60 km/480 hm in 2 Wochen, Zeit Mo–So [0.25, 1.0, 1.0, 0.5, 0.5, 2.5, 2.0] (7.8 h), Ausfälle 20 %, unter der Woche +32 %, fährt 122 % der Dauer, pendelt 90 min [#20787065263]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20787063743: PERFORMANCE, GRAN_FONDO COMPETE 115 km/230 hm in 2 Wochen, Zeit Mo–So [3.0, 3.25, 2.75, 2.5, 3.0, 5.5, 5.0] (25.0 h), Ausfälle 24 %, fährt 93 % der Dauer [#20787063743]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20787133482: BEGINNER, BIKEPACKING COMPETE 1556 km/32676 hm in 5 Wochen, Zeit Mo–So [0.75, 0.0, 2.0, 0.0, 0.0, 0.0, 0.0] (2.8 h), Ausfälle 10 %, fährt 93 % der Dauer, Urlaub Woche 3 (3 Wo.), krank Woche 4 (12 Tage) [#20787133482]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20787063207: PERFORMANCE, ROAD_RACE COMPETE 184 km/3680 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.5, 4.5] (8.0 h), Ausfälle 12 %, fährt 92 % der Dauer, krank Woche 1 (13 Tage) [#20787063207]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20787071298: BEGINNER, BIKEPACKING FINISH 855 km/10260 hm in 2 Wochen, Zeit Mo–So [1.0, 1.25, 0.75, 0.75, 1.0, 3.0, 2.75] (10.5 h), Ausfälle 15 %, fährt 99 % der Dauer, pendelt 70 min [#20787071298]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20787096533: PERFORMANCE, GRAVEL COMPETE 66 km/1386 hm in 10 Wochen, Zeit Mo–So [1.5, 1.25, 2.0, 3.0, 1.75, 2.0, 0.0] (11.5 h), Ausfälle 22 %, fährt 113 % der Dauer, pendelt 50 min, Urlaub Woche 6 (2 Wo.), Rennen Woche 3 [#20787096533]
