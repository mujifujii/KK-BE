# Testkonzept – KrautKontroll Backend

## 1. Teststrategie: die Test-Pyramide

```
        /\        wenige   End-to-End (geplant)
       /  \       einige   Integrationstests  (*IT)
      /____\      viele    Unit-Tests         (*Test)
```

- **Viele Unit-Tests**: schnell, prüfen einzelne Klassen isoliert (Logik).
- **Einige Integrationstests**: prüfen das Zusammenspiel mehrerer Schichten über echte HTTP-Anfragen.
- **Wenige E2E-Tests**: ganze App inkl. Browser/Frontend (noch nicht umgesetzt).

## 2. Unit-Tests (`*Test`, Surefire, Phase `test`)

Reines JUnit 5 + AssertJ, **ohne** Spring-Context → Millisekunden.

| Test | prüft |
|---|---|
| `GeoTest` | Distanz, Punkt-im-Polygon, Linien-Schnitt, Projektion auf Weg |
| `WatcherTest` | Notfall = stehen bleiben, `receiveHelp`-Statusverlauf, zum Ziel laufen, aus Zone fliehen |
| `WatcherServiceTest` | anlegen/finden/aktualisieren, unbekannte id → null |
| `DirectiveServiceTest` | IDs, entfernen, `appliesTo` (global vs. Auswahl) |
| `ChaperoneTest` | Modus AUTO/AREA/OFF (`operatesAt`), Einsatzzähler |
| `ChaperoneServiceTest` | Modus/Bereich/Settings setzen |
| `HelpLogTest` | neueste zuerst, Limit |

## 3. Integrationstests (`*IT`, Failsafe, Phase `verify`)

`@SpringBootTest` + `MockMvc`: es werden **echte HTTP-Anfragen** durch die ganze Kette
Controller → Service → Speicher geschickt, inklusive JSON-(De)Serialisierung, Routing,
Dependency Injection und Status-Codes. Das fangen Unit-Tests nicht ab.

| Test | prüft |
|---|---|
| `WatcherControllerIT` | `POST/GET /watchers`, 404 bei unbekannt, `PATCH` Position/Status, `POST /control` |
| `OrchestratorControllerIT` | Direktive anlegen (201 + id), auflisten, einzeln entfernen (204), Watcher onboarden |
| `ChaperoneControllerIT` | Helfer abrufen, Modus setzen, Einsatzbereich setzen (aktiviert AREA) |

**Deterministisch durch Test-Profil:** Die ITs laufen mit `@ActiveProfiles("test")`.
Die `SimulationLoop` ist mit `@Profile("!test")` annotiert und ruht dadurch im Test –
es bewegt sich also nichts und nichts eskaliert, sodass Zusicherungen stabil sind.
Die Startdaten (100 Watcher, 6 Helfer `c1…c6`) werden trotzdem angelegt.

**Namens-/Phasen-Konvention:**
- `*Test` → Surefire → laufen in `mvn test`
- `*IT` → Failsafe → laufen in `mvn verify`

## 4. Ausführen

```bash
./mvnw test      # nur Unit-Tests (schnell)
./mvnw verify    # Unit- + Integrationstests + Coverage-Report
```

Coverage-Report (JaCoCo) nach `verify`: `target/site/jacoco/index.html`.

## 5. In der CI-Pipeline

`.github/workflows/ci.yml`:
- **build**: `./mvnw clean verify` → Unit + Integration + JaCoCo, lädt Coverage als Artefakt hoch.
- **lint**: Checkstyle.
- **docker**: baut das Image (und pusht bei Push nach GHCR).

## 6. Weitere Qualitätsmaßnahmen (neben Tests)

- **Statische Analyse**: Checkstyle (Hausregeln).
- **Code-Coverage**: JaCoCo.
- **Code-Review** über Pull Requests vor dem Merge nach `main`.
- **Reproduzierbarer Build** über Docker.

## 7. Ausblick

- **Testcontainers**: sobald eine echte Datenbank (Postgres) dazukommt → Integrationstests
  gegen eine *echte* DB in einem Wegwerf-Container statt gegen den In-Memory-Speicher.
- **End-to-End**: Frontend + Backend zusammen (z.B. Playwright/Cypress).
