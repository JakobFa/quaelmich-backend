# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

78800 zufällige Fahrer in 1508 s (Startwert-Basis 20803 = 2026-12-16). 3 (0.0 %) mit harten Befunden, 59785 (75.9 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 3 | 0.0 % | 3 | Startwert 20803110174: Woche ab 2027-03-08: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 33826 | 42.9 % | 95272 | Startwert 20803062437: Woche ab 2026-11-09: Frische bis -40 TSB gefallen (Warnung ab -35) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 21339 | 27.1 % | 82190 | Startwert 20803125489: Woche ab 2026-11-16: geplant 86 TSS, 1.5-mal so viel wie zuletzt gefahren (56/Woche, beste Woche 70) |
| # × … – eintönig | 19421 | 24.6 % | 81227 | Startwert 20803062954: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 16311 | 20.7 % | 17663 | Startwert 20803062817: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 3485 | 4.4 % | 21104 | Startwert 20803066462: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3189 | 4.0 % | 3189 | Startwert 20803067177: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2388 | 3.0 % | 2388 | Startwert 20803065682: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2317 | 2.9 % | 4371 | Startwert 20803063943: Woche ab 2026-11-16: Fitness steigt um 9.4 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2169 | 2.8 % | 2169 | Startwert 20803062437: Event-Tag: Frische -7 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2089 | 2.7 % | 2089 | Startwert 20803063161: Event-Tag: Frische -6 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 1821 | 2.3 % | 1821 | Startwert 20803083569: Woche ab 2026-11-30: nach 7 Tagen Krankheit 495 min geplant, mehr als davor (447) |
| Erholungswoche direkt vor dem Tapering | 484 | 0.6 % | 484 | Startwert 20803064387: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 402 | 0.5 % | 402 | Startwert 20803077671: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 86 | 0.1 % | 86 | Startwert 20803111941: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20803110174: AMBITIOUS, GRAVEL FINISH 161 km/644 hm in 20 Wochen, Zeit Mo–So [1.25, 2.0, 2.0, 2.0, 2.5, 5.5, 6.0] (21.3 h), Ausfälle 16 %, fährt 108 % der Dauer [#20803110174]
- **Frische bis # TSB gefallen** – Startwert 20803062437: HOBBY, GRAN_FONDO COMPETE 199 km/2587 hm in 2 Wochen, Zeit Mo–So [1.0, 2.0, 1.0, 1.75, 1.0, 4.0, 4.75] (15.5 h), Ausfälle 15 %, unter der Woche +57 %, fährt 107 % der Dauer, pendelt 50 min [#20803062437]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20803125489: BEGINNER, BIKEPACKING GOOD_TIME 804 km/12060 hm in 2 Wochen, Zeit Mo–So [0.5, 1.75, 0.0, 0.0, 0.0, 0.5, 0.0] (2.8 h), Ausfälle 17 %, unter der Woche +44 %, fährt 87 % der Dauer [#20803125489]
- **# × … – eintönig** – Startwert 20803062954: HOBBY, CRITERIUM COMPETE 41 km/287 hm in 2 Wochen, Zeit Mo–So [1.0, 1.5, 1.25, 1.75, 1.25, 3.5, 4.5] (14.8 h), Ausfälle 14 %, fährt 113 % der Dauer [#20803062954]
- **# Belastungswochen am Stück** – Startwert 20803062817: HOBBY, GRAVEL GOOD_TIME 169 km/1859 hm in 6 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 0.0, 0.75, 3.75, 3.5] (9.3 h), Ausfälle 21 %, fährt 81 % der Dauer, Rennen Woche 5 [#20803062817]
- **harte Einheit am Tag nach # min geplant** – Startwert 20803066462: PERFORMANCE, BIKEPACKING GOOD_TIME 711 km/18486 hm in 2 Wochen, Zeit Mo–So [3.5, 3.5, 2.5, 2.75, 2.0, 5.0, 5.75] (25.0 h), Ausfälle 2 %, fährt 95 % der Dauer [#20803066462]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20803067177: PERFORMANCE, CRITERIUM GOOD_TIME 49 km/1029 hm in 5 Wochen, Zeit Mo–So [1.75, 1.25, 0.0, 3.5, 4.0, 3.0, 0.75] (14.3 h), Ausfälle 10 %, unter der Woche +55 %, fährt 123 % der Dauer, Rennen Woche 2, Reisewoche 5 [#20803067177]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20803065682: AMBITIOUS, BIKEPACKING COMPETE 1477 km/4431 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 2.0] (5.0 h), Ausfälle 11 %, fährt 114 % der Dauer, pendelt 80 min, Urlaub Woche 2 (1 Wo.) [#20803065682]
- **Fitness steigt um # CTL** – Startwert 20803063943: AMBITIOUS, GRAVEL COMPETE 96 km/768 hm in 4 Wochen, Zeit Mo–So [1.5, 2.0, 2.5, 1.75, 2.0, 2.5, 4.75] (17.0 h), Ausfälle 20 %, unter der Woche +24 %, fährt 111 % der Dauer, pendelt 70 min [#20803063943]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20803062437: HOBBY, GRAN_FONDO COMPETE 199 km/2587 hm in 2 Wochen, Zeit Mo–So [1.0, 2.0, 1.0, 1.75, 1.0, 4.0, 4.75] (15.5 h), Ausfälle 15 %, unter der Woche +57 %, fährt 107 % der Dauer, pendelt 50 min [#20803062437]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20803063161: HOBBY, CRITERIUM GOOD_TIME 40 km/160 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 3.25] (4.8 h), Ausfälle 11 %, fährt 111 % der Dauer, pendelt 90 min [#20803063161]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20803083569: HOBBY, GRAVEL COMPETE 153 km/3978 hm in 5 Wochen, Zeit Mo–So [1.0, 1.25, 1.5, 1.75, 1.75, 2.0, 4.75] (14.0 h), Ausfälle 23 %, fährt 106 % der Dauer, Rennen Woche 3, krank Woche 4 (7 Tage), Schichtdienst [#20803083569]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20803064387: AMBITIOUS, BIKEPACKING COMPETE 1501 km/31521 hm in 4 Wochen, Zeit Mo–So [0.0, 1.25, 1.75, 0.0, 0.0, 4.5, 2.5] (10.0 h), Ausfälle 6 %, fährt 102 % der Dauer, pendelt 50 min, Rennen Woche 3, krank Woche 1 (13 Tage), Schichtdienst [#20803064387]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20803077671: AMBITIOUS, TIME_TRIAL FINISH 32 km/544 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 1.75, 1.5, 0.0, 0.0, 1.0] (4.3 h), Ausfälle 18 %, fährt 118 % der Dauer, pendelt 80 min [#20803077671]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20803111941: PERFORMANCE, TIME_TRIAL COMPETE 28 km/392 hm in 9 Wochen, Zeit Mo–So [1.75, 3.25, 2.25, 2.0, 2.5, 5.75, 3.25] (20.8 h), Ausfälle 5 %, fährt 101 % der Dauer, Reisewoche 1 [#20803111941]
