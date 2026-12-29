# Zufallssuche (erfundene Zufallsfahrer im Wochen-Kreislauf)

94800 zufällige Fahrer in 1505 s (Startwert-Basis 20816 = 2026-12-29). 5 (0.0 %) mit harten Befunden, 72045 (76.0 %) mit Warnungen, 15 Arten von Befunden.

Nachstellen: `./gradlew fuzzSimulation -Pseed=<Startwert>` → build/fuzz-rider.md mit Wochenverlauf.

| Art | Fahrer | Anteil | Vorkommen | kürzestes Beispiel |
|---|---|---|---|---|
| HART: Frische bis # TSB gefallen | 5 | 0.0 % | 5 | Startwert 20816081526: Woche ab 2027-01-04: Frische bis -61 TSB gefallen (Grenze -60) |
| Frische bis # TSB gefallen | 40853 | 43.1 % | 115786 | Startwert 20816063469: Woche ab 2026-11-02: Frische bis -35 TSB gefallen (Warnung ab -35, selbst verursacht) |
| geplant # TSS, #-mal so viel wie zuletzt gefahren | 25985 | 27.4 % | 100135 | Startwert 20816062810: Woche ab 2026-11-16: geplant 376 TSS, 2.2-mal so viel wie zuletzt gefahren (174/Woche, beste Woche 301) |
| # × … – eintönig | 22843 | 24.1 % | 95433 | Startwert 20816062545: Woche ab 2026-11-09: 4 × "Lockeres Ausrollen 45 min" – eintönig |
| # Belastungswochen am Stück | 20163 | 21.3 % | 21867 | Startwert 20816063144: Woche ab 2026-11-30: 5 Belastungswochen am Stück |
| harte Einheit am Tag nach # min geplant | 4437 | 4.7 % | 27288 | Startwert 20816064895: 2026-11-09: harte Einheit (Schwelle 1 × 20) am Tag nach 180 min geplant |
| nach dem Rennen keine Entlastung in den # Wochen danach | 3910 | 4.1 % | 3910 | Startwert 20816063116: nach dem Rennen (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Fitness steigt um # CTL | 3087 | 3.3 % | 5971 | Startwert 20816075373: Woche ab 2026-11-16: Fitness steigt um 8.3 CTL (Grenze 8) |
| nach dem Urlaub keine Entlastung in den # Wochen danach | 2945 | 3.1 % | 2945 | Startwert 20816069384: nach dem Urlaub (Woche ab 2026-11-09) keine Entlastung in den 2 Wochen danach |
| Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE | 2676 | 2.8 % | 2676 | Startwert 20816062710: Event-Tag: Frische 26 TSB passt nicht zum Ziel COMPETE |
| Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME | 2572 | 2.7 % | 2572 | Startwert 20816063062: Event-Tag: Frische -7 TSB passt nicht zum Ziel GOOD_TIME |
| nach # Tagen Krankheit # min geplant, mehr als davor | 2143 | 2.3 % | 2143 | Startwert 20816096158: Woche ab 2026-11-30: nach 7 Tagen Krankheit 105 min geplant, mehr als davor (92) |
| Erholungswoche direkt vor dem Tapering | 612 | 0.6 % | 612 | Startwert 20816066571: Woche ab 2026-11-16: Erholungswoche direkt vor dem Tapering |
| Event-Tag: Frische # TSB passt nicht zum Ziel FINISH | 443 | 0.5 % | 443 | Startwert 20816090434: Event-Tag: Frische -12 TSB passt nicht zum Ziel FINISH |
| zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde | 92 | 0.1 % | 92 | Startwert 20816147238: Woche ab 2026-12-07: zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde |

## Beispiel-Fahrer je Art

- **HART: Frische bis # TSB gefallen** – Startwert 20816081526: PERFORMANCE, BIKEPACKING COMPETE 690 km/7590 hm in 11 Wochen, Zeit Mo–So [1.5, 2.25, 3.25, 2.25, 1.5, 4.0, 7.5] (22.3 h), Ausfälle 0 %, fährt 109 % der Dauer, pendelt 30 min, Schichtdienst [#20816081526]
- **Frische bis # TSB gefallen** – Startwert 20816063469: AMBITIOUS, GRAN_FONDO GOOD_TIME 151 km/906 hm in 2 Wochen, Zeit Mo–So [1.5, 2.5, 2.25, 1.25, 1.75, 4.0, 2.0] (15.3 h), Ausfälle 15 %, unter der Woche +21 %, fährt 79 % der Dauer, pendelt 50 min [#20816063469]
- **geplant # TSS, #-mal so viel wie zuletzt gefahren** – Startwert 20816062810: AMBITIOUS, BIKEPACKING COMPETE 313 km/7825 hm in 3 Wochen, Zeit Mo–So [2.0, 2.25, 0.0, 2.25, 1.75, 1.0, 2.0] (11.3 h), Ausfälle 15 %, fährt 97 % der Dauer, Schichtdienst [#20816062810]
- **# × … – eintönig** – Startwert 20816062545: AMBITIOUS, CRITERIUM GOOD_TIME 38 km/760 hm in 2 Wochen, Zeit Mo–So [1.75, 2.25, 2.0, 2.0, 1.0, 5.0, 3.75] (17.8 h), Ausfälle 21 %, fährt 117 % der Dauer [#20816062545]
- **# Belastungswochen am Stück** – Startwert 20816063144: AMBITIOUS, GRAN_FONDO GOOD_TIME 137 km/822 hm in 6 Wochen, Zeit Mo–So [0.0, 1.0, 0.0, 0.0, 2.5, 0.0, 2.0] (5.5 h), Ausfälle 5 %, unter der Woche +23 %, fährt 98 % der Dauer [#20816063144]
- **harte Einheit am Tag nach # min geplant** – Startwert 20816064895: AMBITIOUS, GRAVEL FINISH 94 km/752 hm in 2 Wochen, Zeit Mo–So [1.75, 0.0, 0.0, 0.75, 0.0, 4.25, 4.5] (11.3 h), Ausfälle 12 %, fährt 87 % der Dauer, Schichtdienst [#20816064895]
- **nach dem Rennen keine Entlastung in den # Wochen danach** – Startwert 20816063116: AMBITIOUS, CRITERIUM COMPETE 63 km/1638 hm in 5 Wochen, Zeit Mo–So [1.5, 2.0, 1.25, 1.0, 1.75, 4.0, 5.5] (17.0 h), Ausfälle 11 %, fährt 89 % der Dauer, Urlaub Woche 3 (3 Wo.), Rennen Woche 2, krank Woche 4 (8 Tage), Reisewoche 5 [#20816063116]
- **Fitness steigt um # CTL** – Startwert 20816075373: PERFORMANCE, GRAN_FONDO COMPETE 216 km/3456 hm in 4 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 4.75, 7.75] (12.5 h), Ausfälle 13 %, fährt 121 % der Dauer, pendelt 80 min, krank Woche 4 (9 Tage) [#20816075373]
- **nach dem Urlaub keine Entlastung in den # Wochen danach** – Startwert 20816069384: HOBBY, TIME_TRIAL COMPETE 46 km/1058 hm in 5 Wochen, Zeit Mo–So [1.5, 1.25, 1.5, 1.75, 1.75, 4.0, 4.5] (16.3 h), Ausfälle 11 %, fährt 110 % der Dauer, pendelt 90 min, Urlaub Woche 2 (1 Wo.) [#20816069384]
- **Event-Tag: Frische # TSB passt nicht zum Ziel COMPETE** – Startwert 20816062710: AMBITIOUS, CRITERIUM COMPETE 53 km/371 hm in 2 Wochen, Zeit Mo–So [1.5, 2.0, 1.5, 1.75, 1.25, 5.25, 5.0] (18.3 h), Ausfälle 16 %, unter der Woche +51 %, fährt 79 % der Dauer [#20816062710]
- **Event-Tag: Frische # TSB passt nicht zum Ziel GOOD_TIME** – Startwert 20816063062: HOBBY, GRAVEL GOOD_TIME 90 km/1260 hm in 2 Wochen, Zeit Mo–So [1.25, 1.25, 0.75, 1.5, 1.0, 3.25, 2.75] (11.8 h), Ausfälle 20 %, fährt 104 % der Dauer, pendelt 80 min, Schichtdienst [#20816063062]
- **nach # Tagen Krankheit # min geplant, mehr als davor** – Startwert 20816096158: HOBBY, ULTRA FINISH 1440 km/23040 hm in 5 Wochen, Zeit Mo–So [0.0, 2.0, 0.0, 0.0, 0.0, 0.0, 0.75] (2.8 h), Ausfälle 12 %, fährt 114 % der Dauer, krank Woche 4 (7 Tage) [#20816096158]
- **Erholungswoche direkt vor dem Tapering** – Startwert 20816066571: PERFORMANCE, TIME_TRIAL COMPETE 80 km/400 hm in 4 Wochen, Zeit Mo–So [2.5, 2.0, 2.5, 1.25, 2.5, 3.75, 4.0] (18.5 h), Ausfälle 11 %, fährt 94 % der Dauer, pendelt 70 min, krank Woche 1 (12 Tage), Reisewoche 2, Schichtdienst [#20816066571]
- **Event-Tag: Frische # TSB passt nicht zum Ziel FINISH** – Startwert 20816090434: BEGINNER, GRAVEL FINISH 164 km/2788 hm in 2 Wochen, Zeit Mo–So [1.0, 0.75, 0.0, 1.0, 1.0, 1.5, 1.0] (6.3 h), Ausfälle 5 %, fährt 79 % der Dauer, pendelt 90 min, Schichtdienst [#20816090434]
- **zwei Erholungswochen hintereinander, obwohl die erste ruhig gefahren wurde** – Startwert 20816147238: PERFORMANCE, BIKEPACKING FINISH 1003 km/23069 hm in 12 Wochen, Zeit Mo–So [0.0, 0.0, 0.0, 0.0, 0.0, 3.5, 2.5] (6.0 h), Ausfälle 0 %, unter der Woche +35 %, fährt 126 % der Dauer, Rennen Woche 4 [#20816147238]
