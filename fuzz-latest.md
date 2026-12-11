# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

95200 zufällige Fahrer in 1500 s (Startwert-Basis 20798 = 2026-12-11). 6 (0.0 %) mit harten Befunden, 72432 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 6 | 0.0 % | 6 | Startwert 20798122593: Woche ab 2026-12-14: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 40975 | 43.0 % | 115179 | Startwert 20798064166: Woche ab 2026-11-02: Frische bis -35 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 26112 | 27.4 % | 99506 | Startwert 20798064491: Woche ab 2026-11-16: geplant 124 TSS, 2.0-mal so viel wie zuletzt gefahren (62/Woche, beste Woche 112) |
| # × … – eintönig | 22894 | 24.0 % | 96618 | Startwert 20798062531: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20122 | 21.1 % | 21787 | Startwert 20798062695: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4450 | 4.7 % | 27170 | Startwert 20798064166: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3865 | 4.1 % | 3865 | Startwert 20798062751: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2959 | 3.1 % | 5567 | Startwert 20798065155: Woche ab 2026-11-16: Fitness steigt um 8.9 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2921 | 3.1 % | 2921 | Startwert 20798063866: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2623 | 2.8 % | 2623 | Startwert 20798063036: Event-Tag: Frische -10 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2595 | 2.7 % | 2595 | Startwert 20798064166: Event-Tag: Frische 40 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2235 | 2.3 % | 2235 | Startwert 20798064534: Woche ab 2026-12-07: nach 12 Tagen Krankheit 225 min geplant, mehr als davor (220) |
| Erholungswoche direkt vor dem Tapering | 601 | 0.6 % | 601 | Startwert 20798064348: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 466 | 0.5 % | 466 | Startwert 20798063320: Event-Tag: Frische -13 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 105 | 0.1 % | 105 | Startwert 20798126089: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20798122593: PERFORMANCE, GRAVEL GOOD_TIME 242 km/4840 hm in 7 Wochen, Zeit Mo–So [2.5, 1.5, 1.75, 2.75, 2.0, 8.0, 8.0] (26.5 h), Ausfälle 0 %, fährt 108 % der Dauer [#20798122593]
- **Frische bis # TSB gefallen** – Startwert 20798064166: PERFORMANCE, BIKEPACKING GOOD_TIME 607 km/10926 hm in 2 Wochen, Zeit Mo–So [3.25, 3.25, 1.5, 2.5, 2.5, 5.5, 6.0] (24.5 h), Ausfälle 23 %, unter der Woche +40 %, fährt 82 % der Dauer [#20798064166]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20798064491: BEGINNER, CRITERIUM COMPETE 55 km/825 hm in 3 Wochen, Zeit Mo–So [0.0, 0.0, 0.75, 0.75, 1.25, 0.0, 1.5] (4.3 h), Ausfälle 3 %, fährt 81 % der Dauer [#20798064491]
- **# × … – eintönig** – Startwert 20798062531: HOBBY, CRITERIUM COMPETE 51 km/102 hm in 2 Wochen, Zeit Mo–So [1.0, 1.5, 1.5, 1.75, 0.75, 3.25, 2.75] (12.5 h), Ausfälle 24 %, fährt 77 % der Dauer [#20798062531]
- **# Belastungswochen am Stück** – Startwert 20798062695: BEGINNER, GRAVEL FINISH 65 km/195 hm in 6 Wochen, Zeit Mo–So [1.0, 0.5, 0.75, 1.5, 1.25, 2.5, 3.0] (10.5 h), Ausfälle 20 %, fährt 125 % der Dauer [#20798062695]
- **harte Einheit am Tag nach # min geplant** – Startwert 20798064166: PERFORMANCE, BIKEPACKING GOOD_TIME 607 km/10926 hm in 2 Wochen, Zeit Mo–So [3.25, 3.25, 1.5, 2.5, 2.5, 5.5, 6.0] (24.5 h), Ausfälle 23 %, unter der Woche +40 %, fährt 82 % der Dauer [#20798064166]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20798062751: BEGINNER, GRAVEL COMPETE 186 km/3348 hm in 5 Wochen, Zeit Mo–So [0.75, 1.25, 1.25, 0.5, 1.25, 1.75, 1.5] (8.3 h), Ausfälle 5 %, fährt 112 % der Dauer, Rennen Woche 2, krank Woche 1 (9 Tage) [#20798062751]
- **Fitness steigt um # CTL** – Startwert 20798065155: HOBBY, GRAN_FONDO GOOD_TIME 112 km/2464 hm in 4 Wochen, Zeit Mo–So [1.0, 0.75, 1.5, 1.0, 1.75, 1.75, 2.75] (10.5 h), Ausfälle 3 %, fährt 125 % der Dauer, pendelt 60 min, Schichtdienst [#20798065155]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20798063866: BEGINNER, BIKEPACKING GOOD_TIME 422 km/8440 hm in 5 Wochen, Zeit Mo–So [0.0, 0.25, 1.0, 0.0, 0.0, 1.5, 2.75] (5.5 h), Ausfälle 25 %, fährt 127 % der Dauer, pendelt 40 min, Urlaub Woche 2 (1 Wo.) [#20798063866]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20798063036: BEGINNER, CRITERIUM COMPETE 63 km/1134 hm in 2 Wochen, Zeit Mo–So [1.0, 1.0, 1.0, 1.0, 1.0, 1.75, 1.75] (8.5 h), Ausfälle 18 %, fährt 86 % der Dauer, pendelt 70 min [#20798063036]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20798064166: PERFORMANCE, BIKEPACKING GOOD_TIME 607 km/10926 hm in 2 Wochen, Zeit Mo–So [3.25, 3.25, 1.5, 2.5, 2.5, 5.5, 6.0] (24.5 h), Ausfälle 23 %, unter der Woche +40 %, fährt 82 % der Dauer [#20798064166]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20798064534: BEGINNER, BIKEPACKING FINISH 999 km/15984 hm in 6 Wochen, Zeit Mo–So [1.25, 0.0, 1.5, 0.25, 0.75, 0.5, 1.25] (5.5 h), Ausfälle 14 %, unter der Woche +27 %, fährt 93 % der Dauer, krank Woche 4 (12 Tage) [#20798064534]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20798064348: PERFORMANCE, GRAVEL GOOD_TIME 230 km/2990 hm in 4 Wochen, Zeit Mo–So [2.75, 3.0, 2.0, 3.0, 3.25, 5.5, 3.75] (23.3 h), Ausfälle 5 %, fährt 100 % der Dauer, pendelt 80 min, krank Woche 1 (12 Tage) [#20798064348]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20798063320: BEGINNER, CRITERIUM FINISH 33 km/363 hm in 2 Wochen, Zeit Mo–So [0.75, 1.0, 0.75, 0.75, 0.75, 3.0, 2.25] (9.3 h), Ausfälle 17 %, fährt 87 % der Dauer, pendelt 90 min [#20798063320]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20798126089: HOBBY, BIKEPACKING GOOD_TIME 1419 km/21285 hm in 9 Wochen, Zeit Mo–So [2.25, 0.75, 0.75, 0.0, 2.0, 1.75, 0.75] (8.3 h), Ausfälle 18 %, fährt 103 % der Dauer, Rennen Woche 3, Reisewoche 2 [#20798126089]
