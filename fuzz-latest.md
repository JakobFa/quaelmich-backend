# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1164 s (Startwert-Basis 20786 = 2026-11-29). 8 (0.0 %) mit harten Befunden, 76181 (76.2 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 8 | 0.0 % | 9 | Startwert 20786118283: Woche ab 2027-01-04: Frische bis -60 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42908 | 42.9 % | 120550 | Startwert 20786063321: Woche ab 2026-11-02: Frische bis -46 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27139 | 27.1 % | 103341 | Startwert 20786093642: Woche ab 2026-11-16: geplant 101 TSS, 1.6-mal so viel wie zuletzt gefahren (62/Woche, beste Woche 82) |
| # × … – eintönig | 24612 | 24.6 % | 104755 | Startwert 20786062422: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 21087 | 21.1 % | 22849 | Startwert 20786062504: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4498 | 4.5 % | 28354 | Startwert 20786062997: 2026-11-16: harte Einheit (Schwelle 2 × 15) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 4050 | 4.1 % | 4050 | Startwert 20786062390: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3043 | 3.0 % | 5783 | Startwert 20786143774: Woche ab 2026-11-16: Fitness steigt um 8.0 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3039 | 3.0 % | 3039 | Startwert 20786070675: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2736 | 2.7 % | 2736 | Startwert 20786062484: Event-Tag: Frische 40 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2711 | 2.7 % | 2711 | Startwert 20786062683: Event-Tag: Frische 27 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2227 | 2.2 % | 2227 | Startwert 20786139690: Woche ab 2026-12-07: nach 12 Tagen Krankheit 94 min geplant, mehr als davor (86) |
| Erholungswoche direkt vor dem Tapering | 640 | 0.6 % | 640 | Startwert 20786068189: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 482 | 0.5 % | 482 | Startwert 20786068295: Event-Tag: Frische -10 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 121 | 0.1 % | 121 | Startwert 20786147147: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20786118283: PERFORMANCE, ULTRA COMPETE 1112 km/4448 hm in 12 Wochen, Zeit Mo–So [2.75, 2.5, 2.5, 3.0, 3.25, 5.0, 5.5] (24.5 h), Ausfälle 12 %, fährt 104 % der Dauer, pendelt 40 min [#20786118283]
- **Frische bis # TSB gefallen** – Startwert 20786063321: PERFORMANCE, BIKEPACKING COMPETE 988 km/9880 hm in 2 Wochen, Zeit Mo–So [3.25, 2.75, 1.5, 2.5, 2.0, 5.25, 3.25] (20.5 h), Ausfälle 12 %, fährt 105 % der Dauer, pendelt 60 min [#20786063321]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20786093642: BEGINNER, ULTRA COMPETE 1332 km/34632 hm in 2 Wochen, Zeit Mo–So [0.0, 1.25, 0.0, 0.0, 0.75, 0.0, 0.75] (2.8 h), Ausfälle 7 %, fährt 101 % der Dauer [#20786093642]
- **# × … – eintönig** – Startwert 20786062422: PERFORMANCE, TIME_TRIAL COMPETE 71 km/426 hm in 2 Wochen, Zeit Mo–So [1.5, 2.75, 2.25, 2.5, 2.25, 4.75, 3.75] (19.8 h), Ausfälle 17 %, unter der Woche +21 %, fährt 113 % der Dauer [#20786062422]
- **# Belastungswochen am Stück** – Startwert 20786062504: PERFORMANCE, CRITERIUM GOOD_TIME 48 km/288 hm in 6 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 5.75, 7.5] (13.3 h), Ausfälle 8 %, fährt 78 % der Dauer [#20786062504]
- **harte Einheit am Tag nach # min geplant** – Startwert 20786062997: PERFORMANCE, GRAVEL COMPETE 211 km/4431 hm in 2 Wochen, Zeit Mo–So [3.0, 3.25, 1.75, 1.5, 3.0, 4.0, 6.25] (22.8 h), Ausfälle 7 %, fährt 119 % der Dauer [#20786062997]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20786062390: PERFORMANCE, CRITERIUM GOOD_TIME 43 km/430 hm in 5 Wochen, Zeit Mo–So [1.5, 2.0, 2.5, 1.0, 1.75, 2.25, 7.0] (18.0 h), Ausfälle 18 %, unter der Woche +35 %, fährt 108 % der Dauer, Urlaub Woche 4 (3 Wo.), Rennen Woche 2, Schichtdienst [#20786062390]
- **Fitness steigt um # CTL** – Startwert 20786143774: HOBBY, GRAN_FONDO COMPETE 149 km/745 hm in 3 Wochen, Zeit Mo–So [0.0, 1.0, 1.5, 0.75, 0.5, 2.75, 1.75] (8.3 h), Ausfälle 8 %, fährt 130 % der Dauer, pendelt 90 min, krank Woche 1 (14 Tage) [#20786143774]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20786070675: BEGINNER, GRAN_FONDO GOOD_TIME 161 km/3220 hm in 5 Wochen, Zeit Mo–So [0.75, 0.5, 1.5, 0.5, 1.5, 1.75, 1.0] (7.5 h), Ausfälle 10 %, fährt 122 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20786070675]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20786062484: PERFORMANCE, CRITERIUM COMPETE 32 km/64 hm in 2 Wochen, Zeit Mo–So [3.25, 2.0, 3.0, 1.75, 2.5, 5.25, 6.75] (24.5 h), Ausfälle 8 %, unter der Woche +22 %, fährt 129 % der Dauer [#20786062484]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20786062683: PERFORMANCE, GRAVEL GOOD_TIME 102 km/408 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 1.75, 0.0, 1.0, 6.25, 5.75] (16.5 h), Ausfälle 16 %, fährt 122 % der Dauer [#20786062683]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20786139690: HOBBY, TIME_TRIAL FINISH 52 km/1300 hm in 5 Wochen, Zeit Mo–So [2.0, 0.0, 2.25, 0.0, 0.0, 0.5, 0.0] (4.8 h), Ausfälle 15 %, fährt 112 % der Dauer, krank Woche 4 (12 Tage), Reisewoche 2, Schichtdienst [#20786139690]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20786068189: HOBBY, GRAVEL GOOD_TIME 138 km/2760 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.5, 1.25] (4.8 h), Ausfälle 0 %, fährt 77 % der Dauer, krank Woche 1 (11 Tage), Reisewoche 1 [#20786068189]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20786068295: HOBBY, GRAN_FONDO FINISH 184 km/1104 hm in 2 Wochen, Zeit Mo–So [0.0, 1.75, 2.0, 1.0, 1.5, 2.0, 0.0] (8.3 h), Ausfälle 25 %, fährt 103 % der Dauer, pendelt 50 min [#20786068295]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20786147147: HOBBY, TIME_TRIAL GOOD_TIME 46 km/828 hm in 9 Wochen, Zeit Mo–So [0.0, 1.0, 0.0, 1.0, 1.5, 1.0, 2.75] (7.3 h), Ausfälle 18 %, fährt 109 % der Dauer, krank Woche 1 (8 Tage), Schichtdienst [#20786147147]
