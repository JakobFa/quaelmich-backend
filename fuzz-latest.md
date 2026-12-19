# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 968 s (Startwert-Basis 20806 = 2026-12-19). 5 (0.0 %) mit harten Befunden, 75784 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20806107254: Woche ab 2027-01-18: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42845 | 42.8 % | 119517 | Startwert 20806075550: Woche ab 2026-11-09: Frische bis -44 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27075 | 27.1 % | 103425 | Startwert 20806065624: Woche ab 2026-11-16: geplant 232 TSS, 1.7-mal so viel wie zuletzt gefahren (139/Woche, beste Woche 203) |
| # × … – eintönig | 24820 | 24.8 % | 106202 | Startwert 20806062535: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20700 | 20.7 % | 22383 | Startwert 20806062955: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4409 | 4.4 % | 27606 | Startwert 20806077959: 2026-11-09: harte Einheit (Schwelle 1 × 20) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3995 | 4.0 % | 3995 | Startwert 20806063678: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3102 | 3.1 % | 3102 | Startwert 20806062683: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3014 | 3.0 % | 5627 | Startwert 20806063277: Woche ab 2026-11-16: Fitness steigt um 9.9 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2715 | 2.7 % | 2715 | Startwert 20806062535: Event-Tag: Frische 27 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2565 | 2.6 % | 2565 | Startwert 20806063129: Event-Tag: Frische 27 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2285 | 2.3 % | 2285 | Startwert 20806075620: Woche ab 2026-11-30: nach 7 Tagen Krankheit 497 min geplant, mehr als davor (489) |
| Erholungswoche direkt vor dem Tapering | 658 | 0.7 % | 658 | Startwert 20806065404: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 492 | 0.5 % | 492 | Startwert 20806098105: Event-Tag: Frische -14 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 129 | 0.1 % | 129 | Startwert 20806094447: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20806107254: PERFORMANCE, GRAVEL FINISH 222 km/5328 hm in 12 Wochen, Zeit Mo–So [2.25, 1.5, 2.5, 2.75, 3.25, 5.25, 7.75] (25.3 h), Ausfälle 8 %, fährt 88 % der Dauer, pendelt 40 min, Rennen Woche 2, krank Woche 12 (20 Tage) [#20806107254]
- **Frische bis # TSB gefallen** – Startwert 20806075550: PERFORMANCE, ROAD_RACE FINISH 218 km/3706 hm in 2 Wochen, Zeit Mo–So [1.75, 2.0, 3.25, 1.5, 2.5, 5.5, 6.5] (23.0 h), Ausfälle 11 %, fährt 125 % der Dauer, pendelt 90 min, Schichtdienst [#20806075550]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20806065624: BEGINNER, GRAN_FONDO FINISH 99 km/495 hm in 3 Wochen, Zeit Mo–So [1.25, 0.5, 1.5, 0.75, 1.5, 2.25, 2.5] (10.3 h), Ausfälle 2 %, unter der Woche +24 %, fährt 118 % der Dauer [#20806065624]
- **# × … – eintönig** – Startwert 20806062535: PERFORMANCE, TIME_TRIAL COMPETE 50 km/1200 hm in 2 Wochen, Zeit Mo–So [2.0, 2.0, 2.5, 2.0, 2.25, 4.0, 3.0] (17.8 h), Ausfälle 3 %, unter der Woche +35 %, fährt 96 % der Dauer [#20806062535]
- **# Belastungswochen am Stück** – Startwert 20806062955: PERFORMANCE, ULTRA FINISH 698 km/9772 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 7.0, 6.5] (13.5 h), Ausfälle 7 %, fährt 118 % der Dauer, pendelt 40 min, Urlaub Woche 5 (2 Wo.) [#20806062955]
- **harte Einheit am Tag nach # min geplant** – Startwert 20806077959: BEGINNER, ULTRA FINISH 819 km/9828 hm in 2 Wochen, Zeit Mo–So [0.75, 0.5, 0.0, 0.0, 0.5, 2.0, 3.0] (6.8 h), Ausfälle 18 %, fährt 116 % der Dauer [#20806077959]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20806063678: PERFORMANCE, GRAVEL COMPETE 90 km/540 hm in 5 Wochen, Zeit Mo–So [3.75, 3.75, 1.5, 1.5, 0.0, 0.0, 3.0] (13.5 h), Ausfälle 10 %, unter der Woche +54 %, fährt 77 % der Dauer, pendelt 40 min, Rennen Woche 2 [#20806063678]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20806062683: PERFORMANCE, CRITERIUM GOOD_TIME 51 km/663 hm in 5 Wochen, Zeit Mo–So [1.75, 2.25, 1.5, 2.5, 1.75, 6.25, 4.5] (20.5 h), Ausfälle 17 %, fährt 93 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20806062683]
- **Fitness steigt um # CTL** – Startwert 20806063277: PERFORMANCE, GRAN_FONDO COMPETE 125 km/2875 hm in 4 Wochen, Zeit Mo–So [3.25, 4.25, 4.25, 0.75, 1.0, 1.0, 4.0] (18.5 h), Ausfälle 16 %, fährt 127 % der Dauer, pendelt 40 min, Rennen Woche 4 [#20806063277]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20806062535: PERFORMANCE, TIME_TRIAL COMPETE 50 km/1200 hm in 2 Wochen, Zeit Mo–So [2.0, 2.0, 2.5, 2.0, 2.25, 4.0, 3.0] (17.8 h), Ausfälle 3 %, unter der Woche +35 %, fährt 96 % der Dauer [#20806062535]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20806063129: PERFORMANCE, GRAN_FONDO GOOD_TIME 147 km/1176 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.75, 2.5] (7.3 h), Ausfälle 23 %, fährt 75 % der Dauer [#20806063129]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20806075620: PERFORMANCE, GRAVEL COMPETE 179 km/1611 hm in 5 Wochen, Zeit Mo–So [0.0, 2.25, 0.0, 2.5, 2.0, 3.0, 6.5] (16.3 h), Ausfälle 11 %, unter der Woche +52 %, fährt 110 % der Dauer, krank Woche 4 (7 Tage) [#20806075620]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20806065404: PERFORMANCE, GRAVEL FINISH 167 km/3507 hm in 4 Wochen, Zeit Mo–So [2.5, 1.5, 2.0, 4.0, 0.0, 2.5, 0.0] (12.5 h), Ausfälle 14 %, fährt 126 % der Dauer, Rennen Woche 2, krank Woche 1 (12 Tage) [#20806065404]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20806098105: BEGINNER, BIKEPACKING FINISH 1639 km/31141 hm in 2 Wochen, Zeit Mo–So [1.0, 1.25, 1.25, 1.0, 1.25, 2.25, 2.75] (10.8 h), Ausfälle 13 %, fährt 106 % der Dauer, pendelt 60 min [#20806098105]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20806094447: AMBITIOUS, BIKEPACKING FINISH 646 km/8398 hm in 11 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.25, 3.75] (7.0 h), Ausfälle 12 %, fährt 122 % der Dauer, pendelt 40 min, Rennen Woche 3 [#20806094447]
