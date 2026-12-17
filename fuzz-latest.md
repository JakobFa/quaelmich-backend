# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 992 s (Startwert-Basis 20804 = 2026-12-17). 13 (0.0 %) mit harten Befunden, 75979 (76.0 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 13 | 0.0 % | 16 | Startwert 20804080601: Woche ab 2026-12-14: Frische bis -65 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42811 | 42.8 % | 120896 | Startwert 20804063326: Woche ab 2026-11-02: Frische bis -39 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27231 | 27.2 % | 103976 | Startwert 20804131986: Woche ab 2026-11-16: geplant 101 TSS, 1.8-mal so viel wie zuletzt gefahren (58/Woche, beste Woche 83) |
| # × … – eintönig | 24670 | 24.7 % | 104386 | Startwert 20804062579: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 30 min" – eintönig |
| # Belastungswochen am Stück | 21269 | 21.3 % | 23002 | Startwert 20804063074: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4493 | 4.5 % | 28616 | Startwert 20804064905: 2026-11-09: harte Einheit (Schwelle 2 × 10) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3933 | 3.9 % | 3933 | Startwert 20804063866: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3178 | 3.2 % | 6068 | Startwert 20804064431: Woche ab 2026-11-16: Fitness steigt um 8.0 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2998 | 3.0 % | 2998 | Startwert 20804063410: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2823 | 2.8 % | 2823 | Startwert 20804066271: Event-Tag: Frische 36 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2711 | 2.7 % | 2711 | Startwert 20804063674: Event-Tag: Frische 36 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2258 | 2.3 % | 2258 | Startwert 20804090958: Woche ab 2026-11-30: nach 7 Tagen Krankheit 332 min geplant, mehr als davor (279) |
| Erholungswoche direkt vor dem Tapering | 612 | 0.6 % | 612 | Startwert 20804063538: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 489 | 0.5 % | 489 | Startwert 20804081895: Event-Tag: Frische -11 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 130 | 0.1 % | 130 | Startwert 20804114831: Woche ab 2026-12-14: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20804080601: PERFORMANCE, ULTRA GOOD_TIME 680 km/4760 hm in 9 Wochen, Zeit Mo–So [1.75, 0.0, 2.5, 2.5, 2.0, 4.5, 6.0] (19.3 h), Ausfälle 1 %, fährt 104 % der Dauer, pendelt 40 min [#20804080601]
- **Frische bis # TSB gefallen** – Startwert 20804063326: AMBITIOUS, ROAD_RACE COMPETE 134 km/3484 hm in 2 Wochen, Zeit Mo–So [1.5, 0.0, 0.0, 3.0, 0.75, 0.0, 0.0] (5.3 h), Ausfälle 7 %, fährt 118 % der Dauer, pendelt 90 min, Schichtdienst [#20804063326]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20804131986: AMBITIOUS, GRAVEL COMPETE 216 km/3240 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.75, 0.0, 1.0, 0.0, 0.0] (2.8 h), Ausfälle 16 %, unter der Woche +31 %, fährt 90 % der Dauer [#20804131986]
- **# × … – eintönig** – Startwert 20804062579: HOBBY, GRAVEL FINISH 207 km/3933 hm in 2 Wochen, Zeit Mo–So [0.75, 0.75, 0.75, 0.5, 1.5, 2.25, 1.25] (7.8 h), Ausfälle 9 %, fährt 120 % der Dauer, Schichtdienst [#20804062579]
- **# Belastungswochen am Stück** – Startwert 20804063074: HOBBY, GRAN_FONDO GOOD_TIME 197 km/2758 hm in 6 Wochen, Zeit Mo–So [0.0, 2.25, 0.0, 0.0, 0.0, 0.0, 1.25] (3.5 h), Ausfälle 12 %, fährt 85 % der Dauer, krank Woche 3 (4 Tage) [#20804063074]
- **harte Einheit am Tag nach # min geplant** – Startwert 20804064905: AMBITIOUS, GRAN_FONDO FINISH 123 km/2583 hm in 2 Wochen, Zeit Mo–So [1.0, 0.0, 0.0, 0.0, 0.0, 1.75, 3.0] (5.8 h), Ausfälle 1 %, fährt 109 % der Dauer, pendelt 60 min [#20804064905]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20804063866: AMBITIOUS, GRAN_FONDO GOOD_TIME 232 km/5568 hm in 5 Wochen, Zeit Mo–So [1.0, 2.0, 0.0, 0.5, 0.5, 2.0, 2.25] (8.3 h), Ausfälle 14 %, unter der Woche +25 %, fährt 121 % der Dauer, Rennen Woche 2, krank Woche 5 (6 Tage), Reisewoche 2 [#20804063866]
- **Fitness steigt um # CTL** – Startwert 20804064431: AMBITIOUS, GRAN_FONDO GOOD_TIME 195 km/3510 hm in 4 Wochen, Zeit Mo–So [1.5, 2.25, 1.25, 1.25, 2.0, 4.5, 4.75] (17.5 h), Ausfälle 1 %, fährt 100 % der Dauer, pendelt 60 min [#20804064431]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20804063410: AMBITIOUS, TIME_TRIAL GOOD_TIME 18 km/126 hm in 5 Wochen, Zeit Mo–So [1.25, 1.5, 0.0, 0.5, 3.0, 0.0, 1.75] (8.0 h), Ausfälle 0 %, fährt 86 % der Dauer, Urlaub Woche 2 (1 Wo.), Rennen Woche 4, krank Woche 4 (19 Tage) [#20804063410]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20804066271: PERFORMANCE, ROAD_RACE COMPETE 181 km/1810 hm in 2 Wochen, Zeit Mo–So [4.0, 3.0, 3.5, 2.75, 0.0, 3.25, 3.5] (20.0 h), Ausfälle 5 %, unter der Woche +24 %, fährt 84 % der Dauer, Schichtdienst [#20804066271]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20804063674: PERFORMANCE, CRITERIUM GOOD_TIME 40 km/240 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.25, 6.75] (13.0 h), Ausfälle 11 %, unter der Woche +33 %, fährt 122 % der Dauer [#20804063674]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20804090958: HOBBY, TIME_TRIAL COMPETE 44 km/1100 hm in 5 Wochen, Zeit Mo–So [1.0, 1.0, 1.75, 2.0, 1.5, 2.25, 3.0] (12.5 h), Ausfälle 2 %, fährt 126 % der Dauer, Rennen Woche 2, krank Woche 4 (7 Tage), Reisewoche 2 [#20804090958]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20804063538: AMBITIOUS, ULTRA GOOD_TIME 1228 km/24560 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.5, 1.0, 1.5, 3.0, 3.25] (9.3 h), Ausfälle 7 %, fährt 128 % der Dauer, Urlaub Woche 3 (2 Wo.), krank Woche 1 (11 Tage), Reisewoche 1 [#20804063538]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20804081895: BEGINNER, ROAD_RACE FINISH 135 km/3105 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 2.25, 0.5, 1.75, 0.0, 0.0] (4.5 h), Ausfälle 1 %, fährt 126 % der Dauer, pendelt 50 min [#20804081895]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20804114831: HOBBY, BIKEPACKING GOOD_TIME 1101 km/25323 hm in 11 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 3.75] (6.8 h), Ausfälle 9 %, fährt 76 % der Dauer, pendelt 40 min, Rennen Woche 5, krank Woche 1 (17 Tage) [#20804114831]
