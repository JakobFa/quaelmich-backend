# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

97600 zufällige Fahrer in 1503 s (Startwert-Basis 20812 = 2026-12-25). 7 (0.0 %) mit harten Befunden, 74081 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 7 | 0.0 % | 7 | Startwert 20812107202: Woche ab 2026-11-02: Frische bis -64 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 41699 | 42.7 % | 117196 | Startwert 20812066471: Woche ab 2026-11-02: Frische bis -44 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 26628 | 27.3 % | 102447 | Startwert 20812069814: Woche ab 2026-11-16: geplant 101 TSS, 1.7-mal so viel wie zuletzt gefahren (60/Woche, beste Woche 91) |
| # × … – eintönig | 24478 | 25.1 % | 104580 | Startwert 20812062580: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20258 | 20.8 % | 22010 | Startwert 20812062768: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4285 | 4.4 % | 26592 | Startwert 20812065538: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3902 | 4.0 % | 3902 | Startwert 20812064721: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2979 | 3.1 % | 2979 | Startwert 20812062872: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2929 | 3.0 % | 5676 | Startwert 20812093379: Woche ab 2026-11-16: Fitness steigt um 8.4 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2608 | 2.7 % | 2608 | Startwert 20812065807: Event-Tag: Frische 26 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2589 | 2.7 % | 2589 | Startwert 20812063187: Event-Tag: Frische 29 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2226 | 2.3 % | 2226 | Startwert 20812086103: Woche ab 2026-12-07: nach 10 Tagen Krankheit 150 min geplant, mehr als davor (142) |
| Erholungswoche direkt vor dem Tapering | 658 | 0.7 % | 658 | Startwert 20812066526: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 489 | 0.5 % | 489 | Startwert 20812068300: Event-Tag: Frische -12 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 109 | 0.1 % | 109 | Startwert 20812099074: Woche ab 2026-12-14: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20812107202: PERFORMANCE, CLIMBING, Zeit Mo–So [4.5, 3.75, 5.0, 5.25, 4.0, 5.0, 4.75] (32.3 h), Ausfälle 23 %, fährt 85 % der Dauer, Rennen Woche 14 [#20812107202]
- **Frische bis # TSB gefallen** – Startwert 20812066471: PERFORMANCE, ULTRA FINISH 582 km/9894 hm in 2 Wochen, Zeit Mo–So [2.25, 1.5, 2.25, 2.25, 2.5, 7.25, 6.25] (24.3 h), Ausfälle 19 %, unter der Woche +32 %, fährt 130 % der Dauer [#20812066471]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20812069814: HOBBY, ULTRA COMPETE 1369 km/5476 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 2.5, 0.0, 1.0, 0.0, 0.0] (3.5 h), Ausfälle 18 %, fährt 105 % der Dauer, Schichtdienst [#20812069814]
- **# × … – eintönig** – Startwert 20812062580: PERFORMANCE, CRITERIUM COMPETE 33 km/693 hm in 2 Wochen, Zeit Mo–So [1.25, 2.75, 1.25, 0.75, 1.25, 3.5, 2.0] (12.8 h), Ausfälle 24 %, unter der Woche +49 %, fährt 82 % der Dauer, pendelt 60 min [#20812062580]
- **# Belastungswochen am Stück** – Startwert 20812062768: AMBITIOUS, TIME_TRIAL GOOD_TIME 47 km/611 hm in 6 Wochen, Zeit Mo–So [2.0, 1.25, 1.25, 1.5, 1.5, 2.25, 4.75] (14.5 h), Ausfälle 5 %, fährt 90 % der Dauer, pendelt 30 min, krank Woche 6 (13 Tage) [#20812062768]
- **harte Einheit am Tag nach # min geplant** – Startwert 20812065538: PERFORMANCE, ULTRA GOOD_TIME 337 km/8088 hm in 2 Wochen, Zeit Mo–So [2.75, 0.0, 0.0, 2.75, 0.0, 2.75, 6.75] (15.0 h), Ausfälle 3 %, fährt 92 % der Dauer, pendelt 30 min [#20812065538]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20812064721: AMBITIOUS, ULTRA GOOD_TIME 510 km/12240 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.0, 1.75] (5.8 h), Ausfälle 11 %, unter der Woche +24 %, fährt 80 % der Dauer, pendelt 90 min, Rennen Woche 2 [#20812064721]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20812062872: AMBITIOUS, TIME_TRIAL FINISH 68 km/408 hm in 5 Wochen, Zeit Mo–So [1.25, 0.0, 0.0, 0.0, 0.0, 3.0, 1.0] (5.3 h), Ausfälle 11 %, unter der Woche +43 %, fährt 83 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20812062872]
- **Fitness steigt um # CTL** – Startwert 20812093379: AMBITIOUS, GRAVEL COMPETE 180 km/360 hm in 4 Wochen, Zeit Mo–So [2.0, 2.0, 1.5, 2.25, 2.5, 4.0, 5.0] (19.3 h), Ausfälle 13 %, fährt 117 % der Dauer, pendelt 30 min [#20812093379]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20812065807: PERFORMANCE, GRAN_FONDO COMPETE 93 km/465 hm in 2 Wochen, Zeit Mo–So [0.0, 1.75, 4.0, 4.0, 3.0, 3.75, 3.25] (19.8 h), Ausfälle 20 %, fährt 124 % der Dauer [#20812065807]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20812063187: PERFORMANCE, GRAN_FONDO GOOD_TIME 135 km/1350 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.75, 7.25] (14.0 h), Ausfälle 22 %, fährt 105 % der Dauer [#20812063187]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20812086103: AMBITIOUS, BIKEPACKING COMPETE 1263 km/3789 hm in 6 Wochen, Zeit Mo–So [0.75, 0.0, 2.0, 0.0, 0.0, 0.0, 1.0] (3.8 h), Ausfälle 6 %, fährt 130 % der Dauer, krank Woche 4 (10 Tage) [#20812086103]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20812066526: PERFORMANCE, GRAN_FONDO GOOD_TIME 160 km/1920 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.75, 3.25] (7.0 h), Ausfälle 24 %, fährt 76 % der Dauer, Urlaub Woche 2 (2 Wo.), Rennen Woche 3, krank Woche 1 (11 Tage) [#20812066526]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20812068300: BEGINNER, BIKEPACKING FINISH 1477 km/28063 hm in 2 Wochen, Zeit Mo–So [1.5, 1.0, 1.25, 0.75, 0.75, 2.25, 2.25] (9.8 h), Ausfälle 18 %, fährt 90 % der Dauer, pendelt 90 min, Schichtdienst [#20812068300]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20812099074: AMBITIOUS, ULTRA GOOD_TIME 1465 km/35160 hm in 11 Wochen, Zeit Mo–So [2.0, 0.0, 1.0, 0.0, 2.0, 0.0, 0.0] (5.0 h), Ausfälle 17 %, fährt 121 % der Dauer, pendelt 60 min, Rennen Woche 4, krank Woche 1 (17 Tage) [#20812099074]
