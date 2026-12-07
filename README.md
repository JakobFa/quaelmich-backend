# quaelmich – Backend

**quaelmich** ist eine Trainingsplan-App fürs Radfahren. Aus Profil, Ziel und freier Zeit pro Tag entsteht ein persönlicher Trainingsplan. Er passt sich an das an, was wirklich gefahren wurde.

- **App:** <https://quaelmich.com>
- **API:** <https://api.quaelmich.com> (Beispiel ohne Login: [/workouts](https://api.quaelmich.com/workouts))
- **Frontend-Repository:** [quaelmich-frontend](https://github.com/JakobFa/quaelmich-frontend), dort steht auch die [Anleitung zur App](https://github.com/JakobFa/quaelmich-frontend#so-benutzt-du-die-app)

Dieses Repository enthält die REST-API mit Spring Boot.

## Funktionen

1. Registrieren, anmelden, Passwort zurücksetzen
2. Profil, Ziel und Verfügbarkeit speichern und daraus einen Trainingsplan erstellen
3. Einheiten abhaken, bewerten, leichter oder härter machen, tauschen oder als ausgefallen melden
4. Plan pausieren, krank melden und die Zeit für einzelne Wochen ändern
5. Workout-Bibliothek ansehen und eigene Workouts anlegen, bearbeiten und löschen
6. Weitere Events anlegen, bearbeiten und löschen
7. Fitness, Ermüdung, Form und Fortschritt berechnen
8. Fahrten aus Strava oder intervals.icu übernehmen und mit dem Plan vergleichen
9. Workouts als `.fit`-Datei für Radcomputer und den Plan als Kalender-Abo ausgeben
10. Eigene Daten herunterladen und das Konto löschen

## Tech-Stack

- Java 25, Spring Boot 4, Gradle
- PostgreSQL mit Spring Data JPA, für Tests H2 im Arbeitsspeicher
- Spring Security mit JWT
- GitHub Actions für Build und Tests, Render für das Deployment (Docker)

## Lokal starten

Voraussetzungen: Java 25 und ein laufendes PostgreSQL.

1. Datenbank anlegen (die Tabellen erstellt die App beim Start selbst):

   ```bash
   createdb quaelmich
   ```

2. Backend starten, mit offener Registrierung ohne Einladungscode:

   ```bash
   REGISTRATION_INVITE_ONLY=false REGISTRATION_CONFIRM_EMAIL=false ./gradlew bootRun
   ```

3. Prüfen: <http://localhost:8080/workouts> zeigt die Workout-Bibliothek als JSON.

Für die Oberfläche zusätzlich das [Frontend](https://github.com/JakobFa/quaelmich-frontend#lokal-starten) starten.

### Umgebungsvariablen

Lokal ist keine davon Pflicht. Geheimnisse stehen nur in Umgebungsvariablen, nie im Repository.

| Variable | Bedeutung | Ohne Angabe |
|---|---|---|
| `DATABASE_URL` | JDBC-Adresse der Datenbank | `jdbc:postgresql://localhost:5432/quaelmich` |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Zugang zur Datenbank | Name des Systembenutzers, leeres Passwort |
| `JWT_SECRET` | Signiert die Logins, mindestens 32 Zeichen | zufällig, Logins gelten bis zum Neustart |
| `REGISTRATION_INVITE_ONLY` | Registrierung nur mit Einladungscode | `true` |
| `REGISTRATION_MAX_USERS` | Offene Registrierung: ab so vielen Konten nur noch mit Einladungscode | `100` |
| `REGISTRATION_CONFIRM_EMAIL` | Offene Registrierung: Konto erst nach dem Link aus der Mail | `true` |
| `CORS_ALLOWED_ORIGINS` | Erlaubte Frontend-Adressen | `http://localhost:5173` und die Live-Adressen |
| `INTERVALS_ENCRYPTION_KEY` | Verschlüsselt gespeicherte Zugänge zu Strava und intervals.icu (32 Byte, Base64) | zufällig, Verbindungen gelten bis zum Neustart |
| `STRAVA_CLIENT_ID`, `STRAVA_CLIENT_SECRET` | Zugang zur Strava-API | Strava ist aus |
| `STRAVA_MAX_ATHLETES` | So viele Personen können Strava verbinden | `10` |
| `MAIL_API_KEY` | Mailversand über Resend | Mails stehen nur im Log |

Weitere Einstellungen sind in [application.properties](src/main/resources/application.properties) erklärt.

## API im Überblick

Geschützte Routen erwarten den Header `Authorization: Bearer <Token>`. Das Token liefert `POST /auth/login`.

| Bereich | Routen (Auswahl) | Login nötig |
|---|---|---|
| Konto | `POST /auth/register`, `POST /auth/login` | nein |
| Workout-Bibliothek | `GET /workouts`, `GET /workouts/{id}`, `GET /workouts/{id}/fit` | nein |
| Profil | `GET` und `PUT /me/athlete` | ja |
| Plan | `GET` und `POST /me/plan`, `PUT` und `DELETE /me/plan/pause` | ja |
| Geplante Einheit | `GET /planned-workouts/{id}`, `PUT /planned-workouts/{id}/progress` | ja |
| Eigene Workouts | `GET` und `POST /me/workouts`, `PUT` und `DELETE /me/workouts/{id}` | ja |
| Events | `GET` und `POST /me/events`, `PUT` und `DELETE /me/events/{id}` | ja |
| Fortschritt | `GET /me/progress`, `GET /me/form` | ja |

## Aufbau

Alles liegt unter `src/main/java/io/github/jakobfa/webtechproject`:

| Paket | Inhalt |
|---|---|
| `web` | REST-Controller |
| `service` | Fachlogik, z. B. Planerstellung und Formberechnung |
| `repository`, `model` | Datenbankzugriff und Entitäten |
| `auth`, `config` | Login, Sicherheit, CORS |
| `integration` | Strava und intervals.icu |
| `custom` | eigene Workouts |

## Tests

```bash
./gradlew test
```

Es gibt Unit-Tests, Service-Tests mit Mocks und Tests der REST-API mit MockMvc. Ein Postgres ist dafür nicht nötig. GitHub Actions führt alle Tests bei jedem Pull Request und bei Pushes auf `main`, `release` und `develop` aus ([ci.yml](.github/workflows/ci.yml)).

## Freigabe

Render liefert `main` aus. Die „Nächtliche Freigabe“ übernimmt den Stand von `release` nach `main`, aber nur bei grünen Tests. Dringendes geht per Hand im Tab „Actions“. `develop` ist die Testumgebung und geht nie automatisch live.

## Projektinfo

- **Modul:** Web-Technologien, HTW Berlin
- **Team:** Jakob (Einzelarbeit)
- **Übungsgruppe:** Montag, 12 Uhr – Prof. Dr. Arif Wider
