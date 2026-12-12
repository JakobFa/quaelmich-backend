# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1482 s (Startwert-Basis 20799 = 2026-12-12). 8 (0.0 %) mit harten Befunden, 75919 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 8 | 0.0 % | 10 | Startwert 20799083807: Woche ab 2026-12-14: Frische bis -63 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42860 | 42.9 % | 120580 | Startwert 20799062683: Woche ab 2026-11-02: Frische bis -39 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27450 | 27.5 % | 105662 | Startwert 20799111948: Woche ab 2026-11-16: geplant 127 TSS, 1.6-mal so viel wie zuletzt gefahren (78/Woche, beste Woche 112) |
| # × … – eintönig | 24431 | 24.4 % | 104173 | Startwert 20799062696: Woche ab 2026-11-09: 4 × "Grundlage 60 min" – eintönig |
| # Belastungswochen am Stück | 20784 | 20.8 % | 22536 | Startwert 20799062547: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4338 | 4.3 % | 26704 | Startwert 20799085931: 2026-11-09: harte Einheit (VO2max 5 × 4) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3873 | 3.9 % | 3873 | Startwert 20799063025: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3005 | 3.0 % | 5576 | Startwert 20799070994: Woche ab 2026-11-16: Fitness steigt um 8.9 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3005 | 3.0 % | 3005 | Startwert 20799062945: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2784 | 2.8 % | 2784 | Startwert 20799062785: Event-Tag: Frische -9 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2622 | 2.6 % | 2622 | Startwert 20799064789: Event-Tag: Frische 35 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2328 | 2.3 % | 2328 | Startwert 20799104236: Woche ab 2026-11-30: nach 7 Tagen Krankheit 405 min geplant, mehr als davor (401) |
| Erholungswoche direkt vor dem Tapering | 654 | 0.7 % | 654 | Startwert 20799078826: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 491 | 0.5 % | 491 | Startwert 20799070177: Event-Tag: Frische -12 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 110 | 0.1 % | 110 | Startwert 20799105923: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20799083807: AMBITIOUS, BIKEPACKING GOOD_TIME 246 km/4182 hm in 8 Wochen, Zeit Mo–So [1.5, 1.25, 2.0, 1.75, 1.75, 5.25, 4.75] (18.3 h), Ausfälle 25 %, fährt 106 % der Dauer, pendelt 50 min [#20799083807]
- **Frische bis # TSB gefallen** – Startwert 20799062683: AMBITIOUS, ULTRA COMPETE 609 km/10962 hm in 2 Wochen, Zeit Mo–So [1.25, 2.5, 1.75, 2.25, 2.25, 4.25, 5.25] (19.5 h), Ausfälle 17 %, fährt 87 % der Dauer [#20799062683]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20799111948: BEGINNER, BIKEPACKING COMPETE 1064 km/2128 hm in 2 Wochen, Zeit Mo–So [0.5, 1.0, 1.25, 0.0, 0.75, 0.75, 0.0] (4.3 h), Ausfälle 17 %, fährt 122 % der Dauer, Schichtdienst [#20799111948]
- **# × … – eintönig** – Startwert 20799062696: AMBITIOUS, ROAD_RACE GOOD_TIME 97 km/1843 hm in 2 Wochen, Zeit Mo–So [2.0, 1.75, 1.75, 1.75, 0.0, 1.75, 4.5] (13.5 h), Ausfälle 19 %, fährt 76 % der Dauer [#20799062696]
- **# Belastungswochen am Stück** – Startwert 20799062547: AMBITIOUS, CRITERIUM GOOD_TIME 42 km/714 hm in 6 Wochen, Zeit Mo–So [1.25, 0.75, 2.0, 1.5, 0.0, 4.5, 2.75] (12.8 h), Ausfälle 5 %, fährt 119 % der Dauer, pendelt 80 min, Urlaub Woche 5 (1 Wo.) [#20799062547]
- **harte Einheit am Tag nach # min geplant** – Startwert 20799085931: AMBITIOUS, CRITERIUM COMPETE 64 km/128 hm in 2 Wochen, Zeit Mo–So [2.25, 0.0, 0.5, 2.75, 2.5, 1.25, 2.75] (12.0 h), Ausfälle 14 %, fährt 101 % der Dauer, pendelt 90 min, Schichtdienst [#20799085931]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20799063025: AMBITIOUS, ROAD_RACE GOOD_TIME 83 km/415 hm in 5 Wochen, Zeit Mo–So [1.0, 1.5, 2.0, 1.5, 1.25, 4.25, 3.0] (14.5 h), Ausfälle 7 %, fährt 127 % der Dauer, Rennen Woche 2, Schichtdienst [#20799063025]
- **Fitness steigt um # CTL** – Startwert 20799070994: PERFORMANCE, BIKEPACKING COMPETE 1336 km/2672 hm in 4 Wochen, Zeit Mo–So [3.25, 3.0, 3.0, 3.0, 3.5, 5.75, 5.75] (27.3 h), Ausfälle 3 %, fährt 91 % der Dauer, Reisewoche 2 [#20799070994]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20799062945: AMBITIOUS, GRAN_FONDO GOOD_TIME 204 km/2448 hm in 5 Wochen, Zeit Mo–So [3.0, 0.0, 2.5, 1.5, 1.5, 0.0, 2.5] (11.0 h), Ausfälle 3 %, fährt 113 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20799062945]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20799062785: AMBITIOUS, ROAD_RACE COMPETE 138 km/2484 hm in 2 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 0.0, 0.0, 1.5, 0.0] (2.8 h), Ausfälle 7 %, fährt 122 % der Dauer, pendelt 90 min [#20799062785]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20799064789: PERFORMANCE, GRAVEL GOOD_TIME 58 km/754 hm in 2 Wochen, Zeit Mo–So [1.5, 1.75, 2.0, 0.0, 2.5, 4.25, 7.0] (19.0 h), Ausfälle 6 %, fährt 120 % der Dauer [#20799064789]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20799104236: AMBITIOUS, GRAVEL FINISH 248 km/2976 hm in 5 Wochen, Zeit Mo–So [0.5, 0.75, 1.0, 1.25, 1.25, 2.25, 3.5] (10.5 h), Ausfälle 20 %, fährt 120 % der Dauer, pendelt 20 min, krank Woche 4 (7 Tage), Schichtdienst [#20799104236]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20799078826: HOBBY, ULTRA COMPETE 723 km/18798 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.5, 3.0] (6.5 h), Ausfälle 6 %, fährt 105 % der Dauer, krank Woche 1 (13 Tage), Schichtdienst [#20799078826]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20799070177: BEGINNER, TIME_TRIAL FINISH 82 km/2132 hm in 2 Wochen, Zeit Mo–So [1.0, 1.5, 1.5, 0.5, 0.5, 0.0, 0.0] (5.0 h), Ausfälle 21 %, fährt 95 % der Dauer, pendelt 90 min [#20799070177]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20799105923: PERFORMANCE, ULTRA GOOD_TIME 1054 km/3162 hm in 9 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 7.25, 7.5] (14.8 h), Ausfälle 22 %, fährt 113 % der Dauer, Urlaub Woche 8 (2 Wo.), Schichtdienst [#20799105923]
