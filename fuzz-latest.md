# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

82800 zufällige Fahrer in 1504 s (Startwert-Basis 20814 = 2026-12-27). 3 (0.0 %) mit harten Befunden, 62635 (75.6 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 3 | 0.0 % | 3 | Startwert 20814142422: Woche ab 2027-04-05: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 35288 | 42.6 % | 99038 | Startwert 20814063578: Woche ab 2026-11-02: Frische bis -42 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 22299 | 26.9 % | 87159 | Startwert 20814145027: Woche ab 2026-11-16: geplant 127 TSS, 2.5-mal so viel wie zuletzt gefahren (52/Woche, beste Woche 114) |
| # × … – eintönig | 21069 | 25.4 % | 90552 | Startwert 20814063345: Woche ab 2026-11-09: 4 × "Grundlage 75 min" – eintönig |
| # Belastungswochen am Stück | 16791 | 20.3 % | 18093 | Startwert 20814062747: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3462 | 4.2 % | 20977 | Startwert 20814094974: 2026-11-08: harte Einheit (VO2max 5 × 4) am Tag nach 210 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3277 | 4.0 % | 3277 | Startwert 20814063766: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2512 | 3.0 % | 2512 | Startwert 20814071816: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2247 | 2.7 % | 4252 | Startwert 20814088925: Woche ab 2026-11-16: Fitness steigt um 8.3 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2209 | 2.7 % | 2209 | Startwert 20814064716: Event-Tag: Frische -14 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2094 | 2.5 % | 2094 | Startwert 20814063578: Event-Tag: Frische 30 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1923 | 2.3 % | 1923 | Startwert 20814074954: Woche ab 2026-12-07: nach 12 Tagen Krankheit 180 min geplant, mehr als davor (140) |
| Erholungswoche direkt vor dem Tapering | 543 | 0.7 % | 543 | Startwert 20814068243: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 460 | 0.6 % | 460 | Startwert 20814067825: Event-Tag: Frische -13 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 106 | 0.1 % | 106 | Startwert 20814122686: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20814142422: AMBITIOUS, GRAVEL GOOD_TIME 228 km/2280 hm in 30 Wochen, Zeit Mo–So [1.25, 1.75, 1.75, 1.5, 2.5, 6.0, 3.0] (17.8 h), Ausfälle 22 %, fährt 108 % der Dauer, Rennen Woche 12 [#20814142422]
- **Frische bis # TSB gefallen** – Startwert 20814063578: PERFORMANCE, GRAN_FONDO GOOD_TIME 235 km/4230 hm in 2 Wochen, Zeit Mo–So [2.25, 3.0, 1.5, 3.25, 2.75, 5.5, 6.0] (24.3 h), Ausfälle 12 %, fährt 121 % der Dauer [#20814063578]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20814145027: BEGINNER, GRAN_FONDO FINISH 160 km/1120 hm in 2 Wochen, Zeit Mo–So [0.75, 0.5, 1.5, 0.0, 1.25, 0.0, 0.0] (4.0 h), Ausfälle 14 %, fährt 121 % der Dauer [#20814145027]
- **# × … – eintönig** – Startwert 20814063345: PERFORMANCE, GRAVEL FINISH 134 km/2278 hm in 2 Wochen, Zeit Mo–So [2.25, 1.75, 2.25, 2.75, 1.5, 4.0, 7.5] (22.0 h), Ausfälle 11 %, fährt 80 % der Dauer [#20814063345]
- **# Belastungswochen am Stück** – Startwert 20814062747: PERFORMANCE, CRITERIUM GOOD_TIME 60 km/600 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.0, 6.75] (10.8 h), Ausfälle 5 %, fährt 101 % der Dauer, pendelt 60 min, Urlaub Woche 4 (2 Wo.) [#20814062747]
- **harte Einheit am Tag nach # min geplant** – Startwert 20814094974: PERFORMANCE, ROAD_RACE COMPETE 217 km/3906 hm in 2 Wochen, Zeit Mo–So [4.5, 0.0, 0.0, 4.75, 4.5, 4.5, 3.75] (22.0 h), Ausfälle 8 %, unter der Woche +29 %, fährt 92 % der Dauer [#20814094974]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20814063766: BEGINNER, CRITERIUM FINISH 40 km/400 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.5, 1.0] (3.5 h), Ausfälle 12 %, fährt 103 % der Dauer, Rennen Woche 2 [#20814063766]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20814071816: HOBBY, ULTRA GOOD_TIME 1175 km/8225 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.25, 2.75] (4.0 h), Ausfälle 19 %, unter der Woche +24 %, fährt 77 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 2 [#20814071816]
- **Fitness steigt um # CTL** – Startwert 20814088925: PERFORMANCE, BIKEPACKING COMPETE 1677 km/20124 hm in 4 Wochen, Zeit Mo–So [2.25, 1.5, 0.75, 3.0, 0.0, 0.0, 2.75] (10.3 h), Ausfälle 19 %, fährt 128 % der Dauer, pendelt 60 min, Schichtdienst [#20814088925]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20814064716: BEGINNER, ULTRA COMPETE 480 km/6240 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.5, 0.75, 2.5, 3.0] (6.8 h), Ausfälle 19 %, fährt 120 % der Dauer, pendelt 60 min [#20814064716]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20814063578: PERFORMANCE, GRAN_FONDO GOOD_TIME 235 km/4230 hm in 2 Wochen, Zeit Mo–So [2.25, 3.0, 1.5, 3.25, 2.75, 5.5, 6.0] (24.3 h), Ausfälle 12 %, fährt 121 % der Dauer [#20814063578]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20814074954: HOBBY, GRAN_FONDO FINISH 123 km/1599 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.0, 3.75] (7.8 h), Ausfälle 24 %, fährt 129 % der Dauer, krank Woche 4 (12 Tage), Reisewoche 3 [#20814074954]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20814068243: HOBBY, GRAVEL COMPETE 108 km/2052 hm in 4 Wochen, Zeit Mo–So [1.0, 1.25, 1.5, 0.75, 2.0, 4.0, 4.5] (15.0 h), Ausfälle 17 %, fährt 100 % der Dauer, pendelt 90 min, Urlaub Woche 3 (3 Wo.), krank Woche 1 (12 Tage) [#20814068243]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20814067825: HOBBY, CRITERIUM FINISH 35 km/350 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 2.5, 0.0, 0.0, 0.0, 1.25] (3.8 h), Ausfälle 3 %, fährt 100 % der Dauer, pendelt 90 min [#20814067825]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20814122686: AMBITIOUS, CRITERIUM COMPETE 65 km/1365 hm in 9 Wochen, Zeit Mo–So [2.0, 0.75, 1.75, 0.5, 0.75, 3.5, 4.75] (14.0 h), Ausfälle 20 %, fährt 114 % der Dauer, pendelt 20 min, Reisewoche 2 [#20814122686]
