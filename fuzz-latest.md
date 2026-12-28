# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

100000 zufällige Fahrer in 1343 s (Startwert-Basis 20815 = 2026-12-28). 3 (0.0 %) mit harten Befunden, 75683 (75.7 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 3 | 0.0 % | 3 | Startwert 20815127557: Woche ab 2027-01-25: Frische bis -62 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 42439 | 42.4 % | 118735 | Startwert 20815062771: Woche ab 2026-11-02: Frische bis -56 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 27178 | 27.2 % | 103971 | Startwert 20815078860: Woche ab 2026-11-16: geplant 114 TSS, 1.5-mal so viel wie zuletzt gefahren (75/Woche, beste Woche 98) |
| # × … – eintönig | 24792 | 24.8 % | 105835 | Startwert 20815062877: Woche ab 2026-11-09: 5 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20381 | 20.4 % | 22086 | Startwert 20815062860: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4268 | 4.3 % | 26515 | Startwert 20815068013: 2026-11-09: harte Einheit (Schwelle 3 × 10) am Tag nach 240 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3948 | 3.9 % | 3948 | Startwert 20815062874: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 3139 | 3.1 % | 3139 | Startwert 20815066016: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 2813 | 2.8 % | 5120 | Startwert 20815062889: Woche ab 2026-11-16: Fitness steigt um 9.6 CTL (Grenze 8) |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2587 | 2.6 % | 2587 | Startwert 20815064726: Event-Tag: Frische 31 TSB passt nicht zum Ziel GOOD_TIME |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2540 | 2.5 % | 2540 | Startwert 20815063135: Event-Tag: Frische 25 TSB passt nicht zum Ziel COMPETE |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2331 | 2.3 % | 2331 | Startwert 20815082740: Woche ab 2026-11-30: nach 7 Tagen Krankheit 270 min geplant, mehr als davor (203) |
| Erholungswoche direkt vor dem Tapering | 602 | 0.6 % | 602 | Startwert 20815063813: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 534 | 0.5 % | 534 | Startwert 20815069246: Event-Tag: Frische -11 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 118 | 0.1 % | 118 | Startwert 20815070631: Woche ab 2026-11-30: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20815127557: AMBITIOUS, BIKEPACKING COMPETE 1238 km/21046 hm in 17 Wochen, Zeit Mo–So [2.25, 1.25, 2.0, 2.25, 2.25, 3.25, 5.75] (19.0 h), Ausfälle 9 %, fährt 77 % der Dauer, pendelt 50 min, Urlaub Woche 11 (1 Wo.), Rennen Woche 9 [#20815127557]
- **Frische bis # TSB gefallen** – Startwert 20815062771: AMBITIOUS, BIKEPACKING COMPETE 600 km/4200 hm in 2 Wochen, Zeit Mo–So [2.0, 1.5, 1.75, 1.75, 1.25, 5.5, 5.0] (18.8 h), Ausfälle 15 %, fährt 124 % der Dauer, pendelt 90 min [#20815062771]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20815078860: HOBBY, ULTRA FINISH 576 km/1152 hm in 2 Wochen, Zeit Mo–So [1.25, 0.0, 0.75, 0.0, 1.0, 0.0, 0.5] (3.5 h), Ausfälle 13 %, fährt 76 % der Dauer, Schichtdienst [#20815078860]
- **# × … – eintönig** – Startwert 20815062877: AMBITIOUS, CRITERIUM COMPETE 37 km/111 hm in 2 Wochen, Zeit Mo–So [2.5, 1.25, 1.5, 1.5, 2.5, 3.5, 3.25] (16.0 h), Ausfälle 2 %, fährt 124 % der Dauer [#20815062877]
- **# Belastungswochen am Stück** – Startwert 20815062860: AMBITIOUS, ROAD_RACE FINISH 142 km/2698 hm in 6 Wochen, Zeit Mo–So [1.5, 0.0, 0.5, 0.0, 1.25, 3.5, 2.5] (9.3 h), Ausfälle 23 %, fährt 98 % der Dauer [#20815062860]
- **harte Einheit am Tag nach # min geplant** – Startwert 20815068013: HOBBY, ULTRA COMPETE 1089 km/23958 hm in 2 Wochen, Zeit Mo–So [1.75, 1.5, 1.25, 1.5, 1.75, 2.75, 3.5] (14.0 h), Ausfälle 14 %, unter der Woche +51 %, fährt 81 % der Dauer, Schichtdienst [#20815068013]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20815062874: AMBITIOUS, GRAN_FONDO GOOD_TIME 105 km/1050 hm in 5 Wochen, Zeit Mo–So [2.25, 1.25, 2.25, 2.25, 1.25, 3.25, 4.5] (17.0 h), Ausfälle 13 %, fährt 122 % der Dauer, pendelt 80 min, Urlaub Woche 4 (2 Wo.), Rennen Woche 2 [#20815062874]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20815066016: BEGINNER, ULTRA FINISH 333 km/3330 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 2.5] (4.0 h), Ausfälle 10 %, fährt 115 % der Dauer, Urlaub Woche 2 (1 Wo.) [#20815066016]
- **Fitness steigt um # CTL** – Startwert 20815062889: AMBITIOUS, GRAVEL COMPETE 223 km/446 hm in 4 Wochen, Zeit Mo–So [1.75, 1.25, 2.0, 2.0, 1.75, 5.25, 3.5] (17.5 h), Ausfälle 22 %, fährt 123 % der Dauer, pendelt 90 min [#20815062889]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20815064726: PERFORMANCE, TIME_TRIAL GOOD_TIME 28 km/476 hm in 2 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 6.25, 4.0] (10.3 h), Ausfälle 3 %, unter der Woche +48 %, fährt 77 % der Dauer [#20815064726]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20815063135: PERFORMANCE, ROAD_RACE COMPETE 111 km/666 hm in 2 Wochen, Zeit Mo–So [2.25, 3.5, 2.0, 2.75, 1.75, 8.0, 3.25] (23.5 h), Ausfälle 21 %, fährt 122 % der Dauer [#20815063135]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20815082740: AMBITIOUS, GRAVEL FINISH 180 km/4680 hm in 5 Wochen, Zeit Mo–So [0.0, 0.0, 2.75, 1.25, 2.25, 1.0, 0.0] (7.3 h), Ausfälle 9 %, fährt 123 % der Dauer, krank Woche 4 (7 Tage) [#20815082740]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20815063813: PERFORMANCE, GRAN_FONDO COMPETE 166 km/1992 hm in 4 Wochen, Zeit Mo–So [1.0, 0.0, 1.0, 0.75, 2.25, 2.5, 6.5] (14.0 h), Ausfälle 4 %, fährt 84 % der Dauer, Rennen Woche 4, krank Woche 1 (11 Tage) [#20815063813]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20815069246: BEGINNER, ROAD_RACE FINISH 198 km/2178 hm in 2 Wochen, Zeit Mo–So [0.25, 0.0, 1.0, 0.25, 0.0, 0.0, 0.0] (1.5 h), Ausfälle 0 %, fährt 96 % der Dauer, pendelt 80 min [#20815069246]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20815070631: BEGINNER, ULTRA FINISH 1185 km/23700 hm in 9 Wochen, Zeit Mo–So [1.5, 0.75, 1.25, 1.25, 0.75, 2.0, 3.25] (10.8 h), Ausfälle 22 %, fährt 97 % der Dauer, pendelt 60 min, Rennen Woche 3, Reisewoche 1 [#20815070631]
