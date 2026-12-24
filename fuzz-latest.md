# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1412 s (Startwert-Basis 20811 = 2026-12-24). 8 (0.0 %) mit harten Befunden, 76065 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 8 | 0.0 % | 8 | Startwert 20811082369: Woche ab 2026-12-14: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 43028 | 43.0 % | 120733 | Startwert 20811069082: Woche ab 2026-11-02: Frische bis -48 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27193 | 27.2 % | 103589 | Startwert 20811064476: Woche ab 2026-11-16: geplant 155 TSS, 2.2-mal so viel wie zuletzt gefahren (69/Woche, beste Woche 119) |
| # × … – eintönig | 24034 | 24.0 % | 100559 | Startwert 20811062525: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 21276 | 21.3 % | 23142 | Startwert 20811062811: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4537 | 4.5 % | 27655 | Startwert 20811071679: 2026-11-09: harte Einheit (Norwegian Schwelle 6 × 8) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3994 | 4.0 % | 3994 | Startwert 20811065303: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3093 | 3.1 % | 5813 | Startwert 20811070724: Woche ab 2026-11-16: Fitness steigt um 9.2 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3036 | 3.0 % | 3036 | Startwert 20811064460: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2789 | 2.8 % | 2789 | Startwert 20811065461: Event-Tag: Frische -8 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2556 | 2.6 % | 2556 | Startwert 20811063990: Event-Tag: Frische -16 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2311 | 2.3 % | 2311 | Startwert 20811066645: Woche ab 2026-11-30: nach 7 Tagen Krankheit 167 min geplant, mehr als davor (153) |
| Erholungswoche direkt vor dem Tapering | 605 | 0.6 % | 605 | Startwert 20811066819: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 503 | 0.5 % | 503 | Startwert 20811067148: Event-Tag: Frische -12 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 115 | 0.1 % | 115 | Startwert 20811128954: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20811082369: PERFORMANCE, BIKEPACKING GOOD_TIME 678 km/6102 hm in 8 Wochen, Zeit Mo–So [3.5, 3.25, 2.25, 2.5, 3.5, 6.75, 7.5] (29.3 h), Ausfälle 19 %, unter der Woche +48 %, fährt 110 % der Dauer, pendelt 30 min [#20811082369]
- **Frische bis # TSB gefallen** – Startwert 20811069082: HOBBY, GRAVEL COMPETE 145 km/435 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 1.75, 1.75, 1.75, 3.5, 2.5] (14.5 h), Ausfälle 25 %, fährt 118 % der Dauer, Schichtdienst [#20811069082]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20811064476: BEGINNER, TIME_TRIAL COMPETE 41 km/205 hm in 3 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.25, 0.0, 1.5, 1.75] (4.5 h), Ausfälle 20 %, fährt 96 % der Dauer, krank Woche 1 (6 Tage) [#20811064476]
- **# × … – eintönig** – Startwert 20811062525: HOBBY, CRITERIUM COMPETE 53 km/689 hm in 2 Wochen, Zeit Mo–So [1.0, 1.75, 1.25, 1.5, 0.75, 4.75, 2.25] (13.3 h), Ausfälle 19 %, fährt 123 % der Dauer [#20811062525]
- **# Belastungswochen am Stück** – Startwert 20811062811: HOBBY, GRAN_FONDO GOOD_TIME 86 km/1376 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.5, 3.0] (5.5 h), Ausfälle 19 %, fährt 108 % der Dauer, pendelt 90 min, krank Woche 1 (5 Tage), Schichtdienst [#20811062811]
- **harte Einheit am Tag nach # min geplant** – Startwert 20811071679: HOBBY, GRAN_FONDO COMPETE 196 km/1372 hm in 2 Wochen, Zeit Mo–So [1.25, 0.5, 0.5, 0.0, 0.0, 3.0, 3.0] (8.3 h), Ausfälle 13 %, fährt 96 % der Dauer, pendelt 50 min [#20811071679]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20811065303: BEGINNER, GRAVEL GOOD_TIME 247 km/3705 hm in 5 Wochen, Zeit Mo–So [0.0, 0.75, 0.0, 0.5, 1.0, 1.5, 2.5] (6.3 h), Ausfälle 16 %, fährt 124 % der Dauer, Rennen Woche 2 [#20811065303]
- **Fitness steigt um # CTL** – Startwert 20811070724: AMBITIOUS, ULTRA GOOD_TIME 953 km/5718 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.75, 5.0] (7.8 h), Ausfälle 10 %, fährt 113 % der Dauer, pendelt 80 min, Schichtdienst [#20811070724]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20811064460: BEGINNER, ROAD_RACE FINISH 116 km/1044 hm in 5 Wochen, Zeit Mo–So [0.75, 1.0, 1.25, 1.25, 0.75, 2.75, 1.5] (9.3 h), Ausfälle 16 %, fährt 77 % der Dauer, pendelt 40 min, Urlaub Woche 2 (1 Wo.) [#20811064460]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20811065461: HOBBY, TIME_TRIAL COMPETE 21 km/189 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 2.25, 2.0, 0.0, 1.5, 1.0] (6.8 h), Ausfälle 17 %, fährt 110 % der Dauer, pendelt 50 min [#20811065461]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20811063990: BEGINNER, ROAD_RACE GOOD_TIME 146 km/1314 hm in 2 Wochen, Zeit Mo–So [0.75, 1.25, 1.5, 1.0, 1.25, 3.5, 3.25] (12.5 h), Ausfälle 6 %, fährt 92 % der Dauer, pendelt 90 min [#20811063990]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20811066645: HOBBY, TIME_TRIAL COMPETE 31 km/589 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.75, 0.0, 0.75, 3.0] (5.5 h), Ausfälle 18 %, fährt 80 % der Dauer, krank Woche 4 (7 Tage) [#20811066645]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20811066819: HOBBY, GRAVEL FINISH 80 km/960 hm in 4 Wochen, Zeit Mo–So [0.75, 1.5, 1.0, 1.75, 1.0, 2.5, 3.0] (11.5 h), Ausfälle 18 %, unter der Woche +41 %, fährt 80 % der Dauer, pendelt 50 min, krank Woche 1 (13 Tage) [#20811066819]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20811067148: BEGINNER, GRAVEL FINISH 214 km/4922 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 1.0, 0.0, 1.0, 0.75, 0.0] (3.8 h), Ausfälle 8 %, fährt 124 % der Dauer, pendelt 80 min [#20811067148]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20811128954: PERFORMANCE, ROAD_RACE GOOD_TIME 158 km/316 hm in 10 Wochen, Zeit Mo–So [1.75, 2.0, 1.5, 2.25, 3.0, 3.75, 8.0] (22.3 h), Ausfälle 18 %, fährt 94 % der Dauer, Reisewoche 2 [#20811128954]
