# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1491 s (Startwert-Basis 20807 = 2026-12-20). 4 (0.0 %) mit harten Befunden, 76113 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 4 | 0.0 % | 6 | Startwert 20807118404: Woche ab 2026-11-02: Frische bis -62 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 43151 | 43.2 % | 121405 | Startwert 20807062840: Woche ab 2026-11-09: Frische bis -49 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27392 | 27.4 % | 105473 | Startwert 20807100083: Woche ab 2026-11-16: geplant 101 TSS, 1.6-mal so viel wie zuletzt gefahren (65/Woche, beste Woche 84) |
| # × … – eintönig | 24610 | 24.6 % | 103692 | Startwert 20807062681: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 20933 | 20.9 % | 22699 | Startwert 20807063227: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4608 | 4.6 % | 28507 | Startwert 20807066070: 2026-11-09: harte Einheit (VO2max 6 × 2) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3969 | 4.0 % | 3969 | Startwert 20807062519: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3047 | 3.0 % | 3047 | Startwert 20807063025: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3028 | 3.0 % | 5674 | Startwert 20807064595: Woche ab 2026-11-16: Fitness steigt um 9.1 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2733 | 2.7 % | 2733 | Startwert 20807063836: Event-Tag: Frische 25 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2693 | 2.7 % | 2693 | Startwert 20807067392: Event-Tag: Frische -9 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2256 | 2.3 % | 2256 | Startwert 20807070686: Woche ab 2026-11-30: nach 7 Tagen Krankheit 285 min geplant, mehr als davor (277) |
| Erholungswoche direkt vor dem Tapering | 643 | 0.6 % | 643 | Startwert 20807067694: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 504 | 0.5 % | 504 | Startwert 20807062615: Event-Tag: Frische -14 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 115 | 0.1 % | 115 | Startwert 20807133553: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20807118404: PERFORMANCE, ULTRA GOOD_TIME 371 km/6307 hm in 4 Wochen, Zeit Mo–So [3.25, 2.5, 3.0, 2.25, 3.5, 8.0, 8.0] (30.5 h), Ausfälle 21 %, unter der Woche +25 %, fährt 94 % der Dauer, pendelt 40 min, Urlaub Woche 3 (1 Wo.), Rennen Woche 2 [#20807118404]
- **Frische bis # TSB gefallen** – Startwert 20807062840: HOBBY, ULTRA GOOD_TIME 1115 km/12265 hm in 2 Wochen, Zeit Mo–So [1.0, 1.25, 1.25, 1.5, 2.0, 2.25, 3.5] (12.8 h), Ausfälle 5 %, unter der Woche +45 %, fährt 122 % der Dauer, pendelt 60 min [#20807062840]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20807100083: BEGINNER, TIME_TRIAL GOOD_TIME 57 km/1425 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 0.0, 0.0, 2.0, 0.0, 0.0] (3.3 h), Ausfälle 21 %, fährt 80 % der Dauer [#20807100083]
- **# × … – eintönig** – Startwert 20807062681: HOBBY, GRAN_FONDO COMPETE 244 km/1220 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.75, 1.0, 0.75, 1.25, 0.5] (6.0 h), Ausfälle 3 %, fährt 109 % der Dauer, pendelt 20 min [#20807062681]
- **# Belastungswochen am Stück** – Startwert 20807063227: HOBBY, CRITERIUM FINISH 31 km/744 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 3.5] (6.5 h), Ausfälle 20 %, fährt 77 % der Dauer [#20807063227]
- **harte Einheit am Tag nach # min geplant** – Startwert 20807066070: HOBBY, CRITERIUM FINISH 69 km/1173 hm in 2 Wochen, Zeit Mo–So [1.5, 2.0, 1.0, 1.75, 1.75, 3.5, 3.5] (15.0 h), Ausfälle 10 %, fährt 91 % der Dauer, pendelt 20 min, Schichtdienst [#20807066070]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20807062519: HOBBY, BIKEPACKING COMPETE 1473 km/4419 hm in 5 Wochen, Zeit Mo–So [1.5, 1.0, 0.5, 1.25, 1.5, 1.5, 3.5] (10.8 h), Ausfälle 23 %, fährt 106 % der Dauer, Rennen Woche 2 [#20807062519]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20807063025: HOBBY, CRITERIUM FINISH 57 km/627 hm in 5 Wochen, Zeit Mo–So [1.0, 1.75, 1.75, 1.0, 1.0, 2.0, 4.25] (12.8 h), Ausfälle 0 %, unter der Woche +34 %, fährt 87 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 2, Reisewoche 2, Schichtdienst [#20807063025]
- **Fitness steigt um # CTL** – Startwert 20807064595: AMBITIOUS, ROAD_RACE COMPETE 214 km/5136 hm in 4 Wochen, Zeit Mo–So [2.0, 1.75, 1.75, 0.0, 0.75, 4.25, 3.0] (13.5 h), Ausfälle 22 %, fährt 124 % der Dauer, pendelt 70 min [#20807064595]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20807063836: AMBITIOUS, CRITERIUM COMPETE 62 km/372 hm in 2 Wochen, Zeit Mo–So [2.0, 1.5, 1.5, 2.25, 2.5, 5.25, 2.25] (17.3 h), Ausfälle 24 %, fährt 80 % der Dauer [#20807063836]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20807067392: HOBBY, BIKEPACKING GOOD_TIME 282 km/3384 hm in 2 Wochen, Zeit Mo–So [0.0, 1.5, 0.0, 0.75, 0.0, 1.5, 1.75] (5.5 h), Ausfälle 7 %, fährt 129 % der Dauer, pendelt 50 min [#20807067392]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20807070686: AMBITIOUS, TIME_TRIAL GOOD_TIME 50 km/550 hm in 5 Wochen, Zeit Mo–So [2.0, 2.75, 2.5, 1.0, 0.5, 0.75, 0.0] (9.5 h), Ausfälle 4 %, fährt 126 % der Dauer, krank Woche 4 (7 Tage) [#20807070686]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20807067694: AMBITIOUS, BIKEPACKING FINISH 1365 km/35490 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.25, 3.25] (5.5 h), Ausfälle 6 %, fährt 106 % der Dauer, krank Woche 1 (11 Tage) [#20807067694]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20807062615: HOBBY, TIME_TRIAL FINISH 84 km/840 hm in 2 Wochen, Zeit Mo–So [1.0, 1.75, 1.75, 1.25, 1.25, 4.5, 4.5] (16.0 h), Ausfälle 4 %, unter der Woche +55 %, fährt 122 % der Dauer, pendelt 90 min [#20807062615]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20807133553: HOBBY, BIKEPACKING GOOD_TIME 1002 km/19038 hm in 9 Wochen, Zeit Mo–So [0.0, 2.5, 1.75, 0.0, 0.0, 0.5, 2.25] (7.0 h), Ausfälle 7 %, fährt 115 % der Dauer, Rennen Woche 5, Reisewoche 2 [#20807133553]
