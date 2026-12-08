# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1353 s (Startwert-Basis 20795 = 2026-12-08). 7 (0.0 %) mit harten Befunden, 75907 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 7 | 0.0 % | 7 | Startwert 20795127706: Woche ab 2027-01-04: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42668 | 42.7 % | 119352 | Startwert 20795062851: Woche ab 2026-11-02: Frische bis -37 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27227 | 27.2 % | 104457 | Startwert 20795063452: Woche ab 2026-11-16: geplant 413 TSS, 3.7-mal so viel wie zuletzt gefahren (112/Woche, beste Woche 210) |
| # × … – eintönig | 24975 | 25.0 % | 106951 | Startwert 20795062922: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20771 | 20.8 % | 22471 | Startwert 20795062516: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4368 | 4.4 % | 26398 | Startwert 20795079457: 2026-11-06: harte Einheit (Schwelle 3 × 18) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4079 | 4.1 % | 4079 | Startwert 20795063088: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3025 | 3.0 % | 3025 | Startwert 20795066677: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2936 | 2.9 % | 5519 | Startwert 20795070599: Woche ab 2026-11-16: Fitness steigt um 8.4 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2693 | 2.7 % | 2693 | Startwert 20795063913: Event-Tag: Frische -7 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2623 | 2.6 % | 2623 | Startwert 20795062851: Event-Tag: Frische -6 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2359 | 2.4 % | 2359 | Startwert 20795114827: Woche ab 2026-11-30: nach 7 Tagen Krankheit 180 min geplant, mehr als davor (107) |
| Erholungswoche direkt vor dem Tapering | 674 | 0.7 % | 674 | Startwert 20795078090: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 445 | 0.4 % | 445 | Startwert 20795066570: Event-Tag: Frische -14 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 117 | 0.1 % | 117 | Startwert 20795074994: Woche ab 2026-12-21: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20795127706: PERFORMANCE, GRAVEL FINISH 234 km/3510 hm in 10 Wochen, Zeit Mo–So [1.75, 3.25, 2.75, 1.75, 2.75, 5.5, 4.75] (22.5 h), Ausfälle 8 %, fährt 105 % der Dauer, pendelt 30 min [#20795127706]
- **Frische bis # TSB gefallen** – Startwert 20795062851: HOBBY, TIME_TRIAL GOOD_TIME 37 km/74 hm in 2 Wochen, Zeit Mo–So [1.25, 0.75, 1.25, 1.5, 1.75, 1.0, 0.0] (7.5 h), Ausfälle 11 %, fährt 121 % der Dauer, pendelt 80 min [#20795062851]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20795063452: HOBBY, GRAVEL FINISH 159 km/1431 hm in 3 Wochen, Zeit Mo–So [1.75, 1.0, 1.25, 1.5, 1.5, 4.25, 3.5] (14.8 h), Ausfälle 1 %, fährt 87 % der Dauer, Reisewoche 2, Schichtdienst [#20795063452]
- **# × … – eintönig** – Startwert 20795062922: HOBBY, CRITERIUM COMPETE 53 km/795 hm in 2 Wochen, Zeit Mo–So [1.5, 2.0, 1.5, 1.75, 1.75, 3.0, 2.25] (13.8 h), Ausfälle 20 %, fährt 128 % der Dauer [#20795062922]
- **# Belastungswochen am Stück** – Startwert 20795062516: HOBBY, ROAD_RACE FINISH 88 km/616 hm in 6 Wochen, Zeit Mo–So [0.0, 0.5, 0.0, 0.75, 1.0, 1.25, 4.0] (7.5 h), Ausfälle 14 %, fährt 101 % der Dauer [#20795062516]
- **harte Einheit am Tag nach # min geplant** – Startwert 20795079457: PERFORMANCE, ROAD_RACE GOOD_TIME 205 km/3485 hm in 2 Wochen, Zeit Mo–So [2.0, 1.75, 2.5, 3.25, 2.75, 5.25, 7.5] (25.0 h), Ausfälle 14 %, fährt 98 % der Dauer, pendelt 90 min, Schichtdienst [#20795079457]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20795063088: HOBBY, GRAN_FONDO GOOD_TIME 168 km/1680 hm in 5 Wochen, Zeit Mo–So [2.25, 0.0, 0.0, 0.0, 0.0, 0.0, 2.5] (4.8 h), Ausfälle 3 %, unter der Woche +30 %, fährt 126 % der Dauer, pendelt 20 min, Rennen Woche 2, Reisewoche 1 [#20795063088]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20795066677: HOBBY, GRAVEL GOOD_TIME 110 km/770 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.25, 2.25] (3.5 h), Ausfälle 23 %, unter der Woche +54 %, fährt 117 % der Dauer, pendelt 50 min, Urlaub Woche 2 (1 Wo.), Rennen Woche 3, krank Woche 3 (14 Tage) [#20795066677]
- **Fitness steigt um # CTL** – Startwert 20795070599: AMBITIOUS, GRAVEL FINISH 209 km/2508 hm in 4 Wochen, Zeit Mo–So [1.25, 1.25, 1.25, 2.25, 2.0, 4.75, 5.5] (18.3 h), Ausfälle 2 %, fährt 119 % der Dauer, Rennen Woche 4 [#20795070599]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20795063913: BEGINNER, ROAD_RACE COMPETE 107 km/1819 hm in 2 Wochen, Zeit Mo–So [1.0, 1.5, 0.5, 0.5, 0.0, 1.25, 0.75] (5.5 h), Ausfälle 15 %, fährt 128 % der Dauer, pendelt 20 min [#20795063913]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20795062851: HOBBY, TIME_TRIAL GOOD_TIME 37 km/74 hm in 2 Wochen, Zeit Mo–So [1.25, 0.75, 1.25, 1.5, 1.75, 1.0, 0.0] (7.5 h), Ausfälle 11 %, fährt 121 % der Dauer, pendelt 80 min [#20795062851]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20795114827: HOBBY, ROAD_RACE COMPETE 194 km/4462 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.0, 0.75, 1.0, 1.75] (4.5 h), Ausfälle 22 %, fährt 101 % der Dauer, krank Woche 4 (7 Tage), Reisewoche 2 [#20795114827]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20795078090: AMBITIOUS, GRAVEL GOOD_TIME 175 km/3325 hm in 4 Wochen, Zeit Mo–So [1.25, 3.5, 0.0, 3.0, 0.0, 0.0, 3.25] (11.0 h), Ausfälle 7 %, unter der Woche +22 %, fährt 113 % der Dauer, krank Woche 1 (13 Tage) [#20795078090]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20795066570: HOBBY, GRAN_FONDO FINISH 206 km/3090 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.5, 0.75, 1.25, 1.0, 2.75] (6.3 h), Ausfälle 19 %, fährt 128 % der Dauer, pendelt 90 min [#20795066570]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20795074994: AMBITIOUS, GRAN_FONDO GOOD_TIME 112 km/336 hm in 12 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 0.0] (1.5 h), Ausfälle 4 %, fährt 123 % der Dauer, pendelt 40 min, Rennen Woche 6, krank Woche 2 (9 Tage), Reisewoche 6, Schichtdienst [#20795074994]
