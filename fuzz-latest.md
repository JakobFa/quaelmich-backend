# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 970 s (Startwert-Basis 20793 = 2026-12-06). 6 (0.0 %) mit harten Befunden, 75836 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 6 | Startwert 20793143103: Woche ab 2026-12-07: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42895 | 42.9 % | 120639 | Startwert 20793065914: Woche ab 2026-11-02: Frische bis -40 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27106 | 27.1 % | 104006 | Startwert 20793155521: Woche ab 2026-11-16: geplant 116 TSS, 2.0-mal so viel wie zuletzt gefahren (57/Woche, beste Woche 105) |
| # × … – eintönig | 24805 | 24.8 % | 106198 | Startwert 20793062592: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20544 | 20.5 % | 22266 | Startwert 20793062523: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4398 | 4.4 % | 26327 | Startwert 20793084028: 2026-11-09: harte Einheit (VO2max 4 × 4) am Tag nach 195 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3965 | 4.0 % | 3965 | Startwert 20793063096: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3141 | 3.1 % | 3141 | Startwert 20793066583: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2977 | 3.0 % | 5595 | Startwert 20793068278: Woche ab 2026-11-16: Fitness steigt um 9.6 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2692 | 2.7 % | 2692 | Startwert 20793064790: Event-Tag: Frische -6 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2622 | 2.6 % | 2622 | Startwert 20793062388: Event-Tag: Frische 25 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2377 | 2.4 % | 2377 | Startwert 20793073232: Woche ab 2026-11-30: nach 7 Tagen Krankheit 180 min geplant, mehr als davor (177) |
| Erholungswoche direkt vor dem Tapering | 637 | 0.6 % | 637 | Startwert 20793082791: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 547 | 0.5 % | 547 | Startwert 20793063438: Event-Tag: Frische -14 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 116 | 0.1 % | 116 | Startwert 20793147690: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20793143103: PERFORMANCE, ULTRA COMPETE 899 km/10788 hm in 7 Wochen, Zeit Mo–So [3.5, 3.25, 4.0, 3.0, 0.0, 3.25, 0.0] (17.0 h), Ausfälle 13 %, fährt 104 % der Dauer, pendelt 50 min [#20793143103]
- **Frische bis # TSB gefallen** – Startwert 20793065914: AMBITIOUS, GRAN_FONDO COMPETE 104 km/1976 hm in 2 Wochen, Zeit Mo–So [1.5, 1.0, 1.5, 1.5, 1.75, 4.5, 4.0] (15.8 h), Ausfälle 0 %, fährt 124 % der Dauer, pendelt 80 min [#20793065914]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20793155521: HOBBY, GRAN_FONDO COMPETE 151 km/3624 hm in 2 Wochen, Zeit Mo–So [1.5, 2.5, 0.0, 0.0, 0.0, 0.0, 0.0] (4.0 h), Ausfälle 1 %, unter der Woche +51 %, fährt 126 % der Dauer [#20793155521]
- **# × … – eintönig** – Startwert 20793062592: PERFORMANCE, CRITERIUM FINISH 35 km/350 hm in 2 Wochen, Zeit Mo–So [1.25, 2.5, 2.5, 1.0, 0.0, 2.0, 6.25] (15.5 h), Ausfälle 12 %, fährt 108 % der Dauer [#20793062592]
- **# Belastungswochen am Stück** – Startwert 20793062523: PERFORMANCE, GRAVEL GOOD_TIME 240 km/2400 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 2.5, 0.0, 0.0, 5.75, 4.0] (12.3 h), Ausfälle 11 %, fährt 97 % der Dauer, Schichtdienst [#20793062523]
- **harte Einheit am Tag nach # min geplant** – Startwert 20793084028: HOBBY, ROAD_RACE COMPETE 186 km/3348 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 1.25, 0.75, 1.5, 1.75, 2.75] (9.3 h), Ausfälle 15 %, fährt 98 % der Dauer, pendelt 80 min, Schichtdienst [#20793084028]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20793063096: PERFORMANCE, BIKEPACKING GOOD_TIME 1345 km/16140 hm in 5 Wochen, Zeit Mo–So [1.5, 0.0, 1.25, 1.5, 0.0, 2.25, 5.75] (12.3 h), Ausfälle 14 %, unter der Woche +22 %, fährt 84 % der Dauer, Rennen Woche 2, krank Woche 4 (19 Tage), Schichtdienst [#20793063096]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20793066583: AMBITIOUS, BIKEPACKING COMPETE 1221 km/17094 hm in 5 Wochen, Zeit Mo–So [2.25, 2.0, 1.75, 1.5, 1.75, 5.75, 5.25] (20.3 h), Ausfälle 5 %, fährt 83 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20793066583]
- **Fitness steigt um # CTL** – Startwert 20793068278: PERFORMANCE, BIKEPACKING GOOD_TIME 1146 km/19482 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 4.0, 4.5, 0.0, 0.0, 3.5] (12.0 h), Ausfälle 9 %, fährt 122 % der Dauer, pendelt 50 min [#20793068278]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20793064790: BEGINNER, GRAVEL COMPETE 227 km/1816 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 1.5] (3.0 h), Ausfälle 18 %, fährt 93 % der Dauer, pendelt 70 min [#20793064790]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20793062388: PERFORMANCE, BIKEPACKING GOOD_TIME 554 km/3878 hm in 2 Wochen, Zeit Mo–So [3.75, 5.25, 0.0, 0.0, 0.0, 0.0, 0.0] (9.0 h), Ausfälle 24 %, fährt 88 % der Dauer [#20793062388]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20793073232: BEGINNER, GRAN_FONDO FINISH 128 km/3328 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.25, 3.25] (5.5 h), Ausfälle 6 %, fährt 83 % der Dauer, krank Woche 4 (7 Tage) [#20793073232]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20793082791: BEGINNER, BIKEPACKING COMPETE 608 km/2432 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.75, 1.5, 1.0, 0.0, 1.5] (4.8 h), Ausfälle 21 %, unter der Woche +43 %, fährt 119 % der Dauer, pendelt 80 min, krank Woche 1 (13 Tage) [#20793082791]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20793063438: BEGINNER, CRITERIUM FINISH 35 km/105 hm in 2 Wochen, Zeit Mo–So [0.75, 1.0, 1.0, 0.5, 1.0, 2.25, 2.25] (8.8 h), Ausfälle 1 %, unter der Woche +22 %, fährt 93 % der Dauer, pendelt 80 min [#20793063438]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20793147690: BEGINNER, GRAN_FONDO COMPETE 243 km/3645 hm in 10 Wochen, Zeit Mo–So [0.0, 1.0, 0.0, 0.0, 1.75, 0.0, 2.0] (4.8 h), Ausfälle 2 %, fährt 90 % der Dauer, pendelt 40 min, Rennen Woche 3, Reisewoche 1 [#20793147690]
