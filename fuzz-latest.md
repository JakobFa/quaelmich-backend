# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

79200 zufällige Fahrer in 1501 s (Startwert-Basis 20808 = 2026-12-21). 4 (0.0 %) mit harten Befunden, 59785 (75.5 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 4 | 0.0 % | 5 | Startwert 20808086387: Woche ab 2026-12-28: Frische bis -67 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 33603 | 42.4 % | 93990 | Startwert 20808065628: Woche ab 2026-11-09: Frische bis -41 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 21455 | 27.1 % | 82574 | Startwert 20808062487: Woche ab 2026-11-16: geplant 211 TSS, 2.4-mal so viel wie zuletzt gefahren (88/Woche, beste Woche 175) |
| # × … – eintönig | 19909 | 25.1 % | 83969 | Startwert 20808062700: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 16111 | 20.3 % | 17458 | Startwert 20808062443: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3320 | 4.2 % | 20910 | Startwert 20808069075: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 195 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3129 | 4.0 % | 3129 | Startwert 20808062964: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2480 | 3.1 % | 2480 | Startwert 20808065028: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2218 | 2.8 % | 4113 | Startwert 20808082314: Woche ab 2026-11-16: Fitness steigt um 10.7 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2053 | 2.6 % | 2053 | Startwert 20808063512: Event-Tag: Frische -5 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2050 | 2.6 % | 2050 | Startwert 20808066500: Event-Tag: Frische -7 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1855 | 2.3 % | 1855 | Startwert 20808068025: Woche ab 2026-11-30: nach 7 Tagen Krankheit 255 min geplant, mehr als davor (246) |
| Erholungswoche direkt vor dem Tapering | 509 | 0.6 % | 509 | Startwert 20808066683: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 416 | 0.5 % | 416 | Startwert 20808065679: Event-Tag: Frische -13 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 91 | 0.1 % | 91 | Startwert 20808124349: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20808086387: PERFORMANCE, BIKEPACKING FINISH 607 km/10319 hm in 14 Wochen, Zeit Mo–So [2.5, 2.75, 3.0, 3.5, 3.25, 2.75, 7.25] (25.0 h), Ausfälle 5 %, fährt 106 % der Dauer [#20808086387]
- **Frische bis # TSB gefallen** – Startwert 20808065628: BEGINNER, GRAN_FONDO FINISH 241 km/1446 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 3.25] (6.3 h), Ausfälle 9 %, unter der Woche +57 %, fährt 128 % der Dauer, Schichtdienst [#20808065628]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20808062487: BEGINNER, GRAVEL COMPETE 176 km/2640 hm in 3 Wochen, Zeit Mo–So [0.75, 1.0, 0.0, 0.75, 0.0, 2.5, 1.75] (6.8 h), Ausfälle 2 %, fährt 80 % der Dauer [#20808062487]
- **# × … – eintönig** – Startwert 20808062700: BEGINNER, GRAN_FONDO COMPETE 92 km/1380 hm in 2 Wochen, Zeit Mo–So [0.75, 0.5, 1.0, 0.75, 1.0, 2.5, 1.5] (8.0 h), Ausfälle 14 %, fährt 116 % der Dauer, pendelt 60 min, Schichtdienst [#20808062700]
- **# Belastungswochen am Stück** – Startwert 20808062443: HOBBY, ROAD_RACE FINISH 139 km/3475 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 2.75, 3.5] (6.3 h), Ausfälle 23 %, unter der Woche +45 %, fährt 88 % der Dauer, pendelt 30 min, Urlaub Woche 5 (3 Wo.) [#20808062443]
- **harte Einheit am Tag nach # min geplant** – Startwert 20808069075: HOBBY, TIME_TRIAL GOOD_TIME 74 km/1110 hm in 2 Wochen, Zeit Mo–So [2.0, 1.5, 2.0, 1.75, 1.75, 3.0, 3.5] (15.5 h), Ausfälle 15 %, fährt 94 % der Dauer, Schichtdienst [#20808069075]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20808062964: BEGINNER, BIKEPACKING FINISH 852 km/3408 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.25, 3.0] (4.3 h), Ausfälle 9 %, fährt 94 % der Dauer, Rennen Woche 2 [#20808062964]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20808065028: BEGINNER, TIME_TRIAL GOOD_TIME 77 km/1771 hm in 5 Wochen, Zeit Mo–So [0.5, 0.0, 0.0, 2.0, 0.0, 0.0, 1.75] (4.3 h), Ausfälle 1 %, fährt 92 % der Dauer, pendelt 80 min, Urlaub Woche 2 (1 Wo.), Rennen Woche 5 [#20808065028]
- **Fitness steigt um # CTL** – Startwert 20808082314: AMBITIOUS, GRAN_FONDO GOOD_TIME 145 km/2610 hm in 4 Wochen, Zeit Mo–So [2.5, 2.5, 2.25, 2.5, 2.25, 3.25, 4.5] (19.8 h), Ausfälle 14 %, fährt 89 % der Dauer, pendelt 90 min, Reisewoche 2 [#20808082314]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20808063512: HOBBY, TIME_TRIAL COMPETE 44 km/836 hm in 2 Wochen, Zeit Mo–So [1.75, 1.25, 0.0, 1.75, 0.0, 2.25, 1.0] (8.0 h), Ausfälle 24 %, fährt 78 % der Dauer, pendelt 90 min [#20808063512]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20808066500: BEGINNER, BIKEPACKING GOOD_TIME 1459 km/13131 hm in 2 Wochen, Zeit Mo–So [0.75, 0.5, 0.5, 0.75, 1.0, 2.0, 1.0] (6.5 h), Ausfälle 1 %, unter der Woche +43 %, fährt 102 % der Dauer, pendelt 80 min [#20808066500]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20808068025: HOBBY, TIME_TRIAL FINISH 54 km/162 hm in 5 Wochen, Zeit Mo–So [0.75, 1.75, 1.25, 1.5, 2.0, 0.0, 0.0] (7.3 h), Ausfälle 5 %, fährt 88 % der Dauer, pendelt 70 min, Rennen Woche 5, krank Woche 4 (7 Tage), Reisewoche 2, Schichtdienst [#20808068025]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20808066683: BEGINNER, GRAVEL GOOD_TIME 199 km/1194 hm in 4 Wochen, Zeit Mo–So [0.75, 1.0, 1.25, 1.5, 0.75, 2.5, 2.25] (10.0 h), Ausfälle 21 %, fährt 123 % der Dauer, pendelt 50 min, krank Woche 1 (11 Tage), Schichtdienst [#20808066683]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20808065679: BEGINNER, TIME_TRIAL FINISH 10 km/80 hm in 2 Wochen, Zeit Mo–So [0.5, 0.0, 0.0, 0.75, 0.75, 0.0, 0.0] (2.0 h), Ausfälle 7 %, fährt 128 % der Dauer, pendelt 90 min [#20808065679]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20808124349: AMBITIOUS, ULTRA COMPETE 1405 km/16860 hm in 11 Wochen, Zeit Mo–So [2.5, 1.75, 1.0, 1.5, 1.25, 2.0, 3.25] (13.3 h), Ausfälle 10 %, fährt 102 % der Dauer, Reisewoche 2 [#20808124349]
