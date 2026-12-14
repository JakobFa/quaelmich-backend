# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

98800 zufällige Fahrer in 1506 s (Startwert-Basis 20801 = 2026-12-14). 8 (0.0 %) mit harten Befunden, 75157 (76.1 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 8 | 0.0 % | 9 | Startwert 20801126611: Woche ab 2027-03-15: Frische bis -64 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42363 | 42.9 % | 118809 | Startwert 20801062676: Woche ab 2026-11-09: Frische bis -45 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 26962 | 27.3 % | 102998 | Startwert 20801097642: Woche ab 2026-11-16: geplant 86 TSS, 1.6-mal so viel wie zuletzt gefahren (54/Woche, beste Woche 77) |
| # × … – eintönig | 24605 | 24.9 % | 104238 | Startwert 20801063419: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 20544 | 20.8 % | 22309 | Startwert 20801063146: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4372 | 4.4 % | 26368 | Startwert 20801063549: 2026-11-09: harte Einheit (VO2max 4 × 4) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3919 | 4.0 % | 3919 | Startwert 20801063649: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3022 | 3.1 % | 3022 | Startwert 20801071974: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2850 | 2.9 % | 5425 | Startwert 20801072600: Woche ab 2026-11-16: Fitness steigt um 9.9 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2669 | 2.7 % | 2669 | Startwert 20801063925: Event-Tag: Frische -7 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2645 | 2.7 % | 2645 | Startwert 20801063549: Event-Tag: Frische -7 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2210 | 2.2 % | 2210 | Startwert 20801073311: Woche ab 2026-12-07: nach 12 Tagen Krankheit 470 min geplant, mehr als davor (411) |
| Erholungswoche direkt vor dem Tapering | 610 | 0.6 % | 610 | Startwert 20801065233: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 481 | 0.5 % | 481 | Startwert 20801064403: Event-Tag: Frische -14 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 108 | 0.1 % | 108 | Startwert 20801146828: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20801126611: PERFORMANCE, GRAVEL COMPETE 152 km/2128 hm in 20 Wochen, Zeit Mo–So [2.75, 3.0, 1.75, 3.25, 2.25, 3.75, 4.25] (21.0 h), Ausfälle 14 %, fährt 107 % der Dauer, pendelt 50 min, krank Woche 7 (20 Tage) [#20801126611]
- **Frische bis # TSB gefallen** – Startwert 20801062676: PERFORMANCE, GRAN_FONDO FINISH 237 km/5214 hm in 2 Wochen, Zeit Mo–So [2.5, 1.5, 3.5, 2.25, 2.5, 5.0, 5.5] (22.8 h), Ausfälle 9 %, fährt 124 % der Dauer [#20801062676]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20801097642: BEGINNER, GRAVEL GOOD_TIME 107 km/321 hm in 2 Wochen, Zeit Mo–So [0.75, 1.25, 0.0, 0.0, 0.0, 0.0, 0.0] (2.0 h), Ausfälle 7 %, fährt 118 % der Dauer [#20801097642]
- **# × … – eintönig** – Startwert 20801063419: BEGINNER, ROAD_RACE GOOD_TIME 93 km/2418 hm in 2 Wochen, Zeit Mo–So [1.5, 1.0, 1.0, 1.25, 1.0, 1.75, 3.5] (11.0 h), Ausfälle 5 %, unter der Woche +44 %, fährt 105 % der Dauer, Schichtdienst [#20801063419]
- **# Belastungswochen am Stück** – Startwert 20801063146: BEGINNER, ROAD_RACE FINISH 168 km/672 hm in 6 Wochen, Zeit Mo–So [0.75, 0.75, 2.25, 2.0, 0.0, 1.25, 0.0] (7.0 h), Ausfälle 2 %, fährt 95 % der Dauer [#20801063146]
- **harte Einheit am Tag nach # min geplant** – Startwert 20801063549: BEGINNER, CRITERIUM COMPETE 43 km/602 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 0.5, 0.0, 1.0, 1.5, 3.0] (7.3 h), Ausfälle 16 %, fährt 87 % der Dauer, pendelt 70 min, Schichtdienst [#20801063549]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20801063649: BEGINNER, GRAN_FONDO FINISH 210 km/4410 hm in 5 Wochen, Zeit Mo–So [0.75, 0.0, 1.5, 0.0, 0.75, 1.5, 0.5] (5.0 h), Ausfälle 8 %, unter der Woche +26 %, fährt 86 % der Dauer, Rennen Woche 2, Reisewoche 5 [#20801063649]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20801071974: HOBBY, GRAN_FONDO COMPETE 109 km/1744 hm in 5 Wochen, Zeit Mo–So [0.0, 0.75, 1.25, 0.0, 0.0, 3.25, 1.75] (7.0 h), Ausfälle 19 %, fährt 90 % der Dauer, Urlaub Woche 2 (1 Wo.), krank Woche 4 (11 Tage) [#20801071974]
- **Fitness steigt um # CTL** – Startwert 20801072600: HOBBY, BIKEPACKING COMPETE 1435 km/25830 hm in 4 Wochen, Zeit Mo–So [1.0, 1.75, 1.75, 1.0, 2.0, 4.5, 4.5] (16.5 h), Ausfälle 21 %, fährt 127 % der Dauer [#20801072600]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20801063925: BEGINNER, TIME_TRIAL GOOD_TIME 86 km/2064 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 1.25, 0.0, 1.5, 0.0] (2.8 h), Ausfälle 18 %, fährt 123 % der Dauer, pendelt 80 min [#20801063925]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20801063549: BEGINNER, CRITERIUM COMPETE 43 km/602 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 0.5, 0.0, 1.0, 1.5, 3.0] (7.3 h), Ausfälle 16 %, fährt 87 % der Dauer, pendelt 70 min, Schichtdienst [#20801063549]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20801073311: AMBITIOUS, ULTRA FINISH 903 km/12642 hm in 6 Wochen, Zeit Mo–So [1.5, 1.0, 1.25, 1.25, 2.5, 4.0, 3.0] (14.5 h), Ausfälle 3 %, fährt 123 % der Dauer, pendelt 60 min, Rennen Woche 4, krank Woche 4 (12 Tage), Reisewoche 3 [#20801073311]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20801065233: HOBBY, ULTRA COMPETE 691 km/4146 hm in 4 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 1.0, 1.5, 2.5, 2.75] (9.0 h), Ausfälle 21 %, fährt 128 % der Dauer, krank Woche 1 (11 Tage), Reisewoche 2 [#20801065233]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20801064403: BEGINNER, BIKEPACKING FINISH 1223 km/3669 hm in 2 Wochen, Zeit Mo–So [1.25, 1.25, 1.0, 0.75, 1.0, 2.25, 3.0] (10.5 h), Ausfälle 22 %, fährt 122 % der Dauer, pendelt 90 min [#20801064403]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20801146828: HOBBY, GRAVEL FINISH 216 km/4536 hm in 9 Wochen, Zeit Mo–So [1.0, 1.0, 2.0, 1.75, 2.0, 1.75, 3.5] (13.0 h), Ausfälle 11 %, fährt 98 % der Dauer, Reisewoche 2 [#20801146828]
