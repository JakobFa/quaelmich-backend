# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1071 s (Startwert-Basis 20820 = 2027-01-02). 5 (0.0 %) mit harten Befunden, 75830 (75.8 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20820120715: Woche ab 2027-01-18: Frische bis -63 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42660 | 42.7 % | 119366 | Startwert 20820062718: Woche ab 2026-11-02: Frische bis -38 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27479 | 27.5 % | 105066 | Startwert 20820062933: Woche ab 2026-11-16: geplant 223 TSS, 2.9-mal so viel wie zuletzt gefahren (77/Woche, beste Woche 175) |
| # × … – eintönig | 24494 | 24.5 % | 102747 | Startwert 20820062718: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20551 | 20.6 % | 22315 | Startwert 20820063103: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4509 | 4.5 % | 27589 | Startwert 20820064984: 2026-11-09: harte Einheit (Norwegian Schwelle 6 × 8) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3991 | 4.0 % | 3991 | Startwert 20820066582: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3000 | 3.0 % | 3000 | Startwert 20820068995: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2991 | 3.0 % | 5541 | Startwert 20820110654: Woche ab 2026-11-16: Fitness steigt um 8.4 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2646 | 2.6 % | 2646 | Startwert 20820062631: Event-Tag: Frische -6 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2531 | 2.5 % | 2531 | Startwert 20820062761: Event-Tag: Frische -5 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2405 | 2.4 % | 2405 | Startwert 20820136558: Woche ab 2026-11-30: nach 7 Tagen Krankheit 165 min geplant, mehr als davor (162) |
| Erholungswoche direkt vor dem Tapering | 661 | 0.7 % | 661 | Startwert 20820072239: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 482 | 0.5 % | 482 | Startwert 20820065467: Event-Tag: Frische -15 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 129 | 0.1 % | 129 | Startwert 20820155362: Woche ab 2026-12-07: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20820120715: PERFORMANCE, BIKEPACKING COMPETE 709 km/1418 hm in 13 Wochen, Zeit Mo–So [3.25, 4.0, 2.0, 2.5, 2.25, 2.75, 4.0] (20.8 h), Ausfälle 17 %, fährt 108 % der Dauer [#20820120715]
- **Frische bis # TSB gefallen** – Startwert 20820062718: HOBBY, CRITERIUM COMPETE 43 km/817 hm in 2 Wochen, Zeit Mo–So [1.5, 2.0, 1.0, 1.5, 1.5, 4.0, 3.75] (15.3 h), Ausfälle 11 %, fährt 91 % der Dauer, pendelt 50 min [#20820062718]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20820062933: HOBBY, BIKEPACKING COMPETE 1471 km/36775 hm in 3 Wochen, Zeit Mo–So [1.5, 0.75, 1.25, 0.75, 0.0, 2.5, 1.5] (8.3 h), Ausfälle 10 %, fährt 76 % der Dauer, krank Woche 1 (15 Tage) [#20820062933]
- **# × … – eintönig** – Startwert 20820062718: HOBBY, CRITERIUM COMPETE 43 km/817 hm in 2 Wochen, Zeit Mo–So [1.5, 2.0, 1.0, 1.5, 1.5, 4.0, 3.75] (15.3 h), Ausfälle 11 %, fährt 91 % der Dauer, pendelt 50 min [#20820062718]
- **# Belastungswochen am Stück** – Startwert 20820063103: HOBBY, TIME_TRIAL COMPETE 10 km/110 hm in 6 Wochen, Zeit Mo–So [1.5, 2.5, 1.5, 0.5, 1.5, 0.75, 1.25] (9.5 h), Ausfälle 19 %, fährt 101 % der Dauer, Rennen Woche 5 [#20820063103]
- **harte Einheit am Tag nach # min geplant** – Startwert 20820064984: AMBITIOUS, TIME_TRIAL COMPETE 86 km/946 hm in 2 Wochen, Zeit Mo–So [2.5, 0.0, 0.0, 0.0, 0.0, 1.25, 2.75] (6.5 h), Ausfälle 21 %, fährt 75 % der Dauer, pendelt 20 min, Schichtdienst [#20820064984]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20820066582: BEGINNER, TIME_TRIAL FINISH 29 km/58 hm in 5 Wochen, Zeit Mo–So [1.0, 1.0, 1.0, 1.0, 0.75, 1.75, 1.5] (8.0 h), Ausfälle 2 %, fährt 94 % der Dauer, Rennen Woche 2, krank Woche 2 (8 Tage) [#20820066582]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20820068995: BEGINNER, ULTRA GOOD_TIME 1265 km/2530 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 3.0] (4.0 h), Ausfälle 16 %, fährt 98 % der Dauer, Urlaub Woche 2 (1 Wo.), krank Woche 5 (8 Tage) [#20820068995]
- **Fitness steigt um # CTL** – Startwert 20820110654: HOBBY, ULTRA COMPETE 1421 km/35525 hm in 3 Wochen, Zeit Mo–So [1.0, 1.5, 2.0, 0.75, 1.75, 4.5, 2.0] (13.5 h), Ausfälle 16 %, fährt 113 % der Dauer, pendelt 90 min, Rennen Woche 2, krank Woche 2 (7 Tage), Reisewoche 1 [#20820110654]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20820062631: HOBBY, BIKEPACKING COMPETE 1537 km/3074 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 1.5, 0.75, 1.5, 1.25, 1.0] (7.8 h), Ausfälle 2 %, fährt 92 % der Dauer, pendelt 50 min [#20820062631]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20820062761: HOBBY, CRITERIUM GOOD_TIME 48 km/96 hm in 2 Wochen, Zeit Mo–So [1.0, 0.75, 1.75, 1.0, 1.25, 4.0, 3.5] (13.3 h), Ausfälle 18 %, fährt 92 % der Dauer, pendelt 80 min [#20820062761]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20820136558: BEGINNER, BIKEPACKING FINISH 505 km/4545 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.75, 3.25] (5.0 h), Ausfälle 14 %, fährt 95 % der Dauer, Urlaub Woche 3 (3 Wo.), krank Woche 4 (7 Tage) [#20820136558]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20820072239: HOBBY, TIME_TRIAL FINISH 81 km/1782 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 2.0, 0.75, 0.75, 1.25, 2.0] (6.8 h), Ausfälle 11 %, fährt 113 % der Dauer, pendelt 60 min, Rennen Woche 2, krank Woche 1 (13 Tage) [#20820072239]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20820065467: HOBBY, ULTRA FINISH 532 km/2128 hm in 2 Wochen, Zeit Mo–So [0.0, 2.75, 2.0, 1.25, 2.5, 0.0, 2.0] (10.5 h), Ausfälle 3 %, fährt 120 % der Dauer, pendelt 80 min [#20820065467]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20820155362: PERFORMANCE, GRAVEL COMPETE 87 km/1914 hm in 11 Wochen, Zeit Mo–So [4.75, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0] (5.8 h), Ausfälle 8 %, fährt 77 % der Dauer, pendelt 70 min, Urlaub Woche 8 (2 Wo.), Rennen Woche 4 [#20820155362]
