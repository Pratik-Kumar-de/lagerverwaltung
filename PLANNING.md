# lagerverwaltung - Planung

Ich habe das Projekt in fünf Milestones und 20 Issues aufgeteilt. Die Stunden sind geschätzt.

| Milestone | Termin |
|---|---|
| M1 Setup & data model | 23.12.2026 |
| M2 Orders & stock | 25.12.2026 |
| M3 Picking & ABC analysis | 27.12.2026 |
| M4 KPI dashboard, export, Swagger | 29.12.2026 |
| M5 Emulation, CI, README | 31.12.2026 |

## M1 Setup & data model (bis 23.12.2026)

### #1 Project setup with Spring Boot and Docker Compose (ca. 2.5 h)
Ich lege das Maven-Projekt (Java 21) mit Packages für die Schichten an, dazu ein Dockerfile und eine Docker-Compose-Datei mit PostgreSQL. springdoc kommt gleich mit rein, damit ich Endpunkte früh ausprobieren kann.

- [ ] `docker compose up` startet Datenbank und Anwendung
- [ ] Es gibt eine zweite Datenbank `lager_test` für Tests
- [ ] Swagger UI öffnet sich im Browser
- [ ] `mvn verify` läuft ohne Fehler

### #2 Database schema (ca. 2 h)
Ich schreibe `schema.sql` mit allen Tabellen, Keys, Constraints und Indizes.

- [ ] Alle Tabellen aus SPEC.md Abschnitt 5 werden angelegt
- [ ] Unique-, Foreign-Key- und Check-Constraints sind in der Datenbank
- [ ] Ein zweiter Start der Anwendung gibt keinen Fehler

### #3 Entities and repositories (ca. 2 h)
Ich schreibe JPA-Entities, die zu den Tabellen passen, und Repositories dort, wo ich sie brauche.

- [ ] Die Anwendung startet mit `ddl-auto=validate`
- [ ] Die Beziehungen zwischen den Entities sind gemappt
- [ ] Status und Bewegungstyp sind Enums

### #4 Test data (ca. 1.5 h)
Ich schreibe `data.sql` mit Lagerplätzen, Artikeln und Bestand.

- [ ] 100 Plätze in den Zonen A, B und C wie in SPEC.md Abschnitt 6
- [ ] 50 Artikel mit Bestand
- [ ] Ein Neustart legt nichts doppelt an

## M2 Orders & stock (bis 25.12.2026)

### #5 Article and location endpoints with error handling (ca. 2 h)
Artikel anlegen und auflisten, Lagerplätze auflisten. Fehler behandle ich an einer Stelle und gebe sie als `ProblemDetail` zurück.

- [ ] POST und GET /api/articles funktionieren, GET /api/locations auch
- [ ] Eine sku, die es schon gibt, gibt 409, leere Felder geben 400

### #6 Put stock into a location and save the history (ca. 2 h)
Man kann Ware in einen Platz einlagern. Jede Änderung schreibe ich in `stock_movement`.

- [ ] POST /api/stock legt Bestand an oder erhöht ihn
- [ ] Eine PUT_IN-Bewegung mit Name, Zeit und Menge wird gespeichert
- [ ] GET /api/stock und GET /api/movements funktionieren

### #7 Create orders and reserve stock (ca. 3 h)
Ein neuer Auftrag reserviert seinen Bestand in einer Transaktion. Ein Row Lock verhindert, dass etwas doppelt vergeben wird.

- [ ] Zuerst wird aus den vorderen Plätzen reserviert
- [ ] Zu wenig Bestand gibt 409 mit sku, angefragter und verfügbarer Menge
- [ ] Ein abgelehnter Auftrag hinterlässt nichts in der Datenbank
- [ ] RESERVE-Bewegungen und Reservierungen werden gespeichert
- [ ] GET /api/orders und GET /api/orders/{id} funktionieren

### #8 Integration tests for articles, stock and orders (ca. 1 h)
Die Tests laufen gegen die Datenbank `lager_test`.

- [ ] Tests für einen guten Auftrag, einen abgelehnten und eine doppelte sku
- [ ] Zwei gleichzeitige Aufträge können nicht beide die letzten Stücke bekommen

## M3 Picking & ABC analysis (bis 27.12.2026)

### #9 Pick list with snake route (ca. 3 h)
Ich erzeuge eine Pickliste, sortiere sie zu einem Laufweg und rechne die Strecke aus.

- [ ] POST /api/orders/{id}/pick-list und GET /api/pick-lists/{id} funktionieren
- [ ] Eine zweite Pickliste für denselben Auftrag gibt 409
- [ ] Die Antwort zeigt die Strecke vor und nach dem Sortieren
- [ ] Unit-Tests für Sortierung und Strecke

### #10 Confirm picking (ca. 1.5 h)
Beim Bestätigen wird die Ware aus dem Bestand gebucht und der Auftrag ist fertig.

- [ ] quantity und reserved gehen runter, PICK-Bewegungen werden gespeichert, der Auftrag ist DONE
- [ ] Zweimal bestätigen gibt 409 und ändert nichts
- [ ] Integrationstest für den ganzen Weg: Auftrag, Pickliste, bestätigen

### #11 ABC analysis (ca. 2.5 h)
Ich zähle mit SQL die Auftragspositionen pro Artikel und setze die Klasse A, B oder C in Java.

- [ ] GET /api/abc-analysis liefert Anzahl, Anteil und Klasse pro Artikel
- [ ] Artikel ohne Aufträge sind C
- [ ] Unit-Tests für die Grenzen 80 % und 95 % und für "keine Aufträge"

### #12 Location suggestions for A articles (ca. 1 h)
Liegt ein A-Artikel weit hinten, schlage ich einen freien Platz in Zone A vor.

- [ ] Jeder Vorschlag zeigt Artikel, jetzigen und vorgeschlagenen Platz
- [ ] Derselbe Platz wird nicht zweimal vorgeschlagen
- [ ] Es wird nichts automatisch umgelagert

## M4 KPI dashboard, export, Swagger (bis 29.12.2026)

### #13 KPI endpoint (ca. 3 h)
Ein Endpunkt liefert alle Kennzahlen. Gerechnet wird mit SQL-Abfragen.

- [ ] Aufträge pro Stunde, offene und fertige Aufträge
- [ ] Warnungen bei knappem Bestand und Füllstand pro Zone
- [ ] Top 10 Artikel
- [ ] Integrationstest für den Endpunkt

### #14 Dashboard page (ca. 2 h)
Eine einfache HTML-Seite zeigt die Daten vom KPI-Endpunkt.

- [ ] Alle Kennzahlen sind zu sehen
- [ ] Die Seite lädt die Daten alle paar Sekunden neu

### #15 CSV export (ca. 2 h)
Bestandsliste und eine Pickliste zum Herunterladen. Excel nur, wenn noch Zeit ist.

- [ ] Beide Dateien öffnen sich richtig in Excel (Spalten und Umlaute)
- [ ] Text mit dem Trennzeichen darin macht die Spalten nicht kaputt

### #16 Swagger descriptions (ca. 1 h)
Ich ergänze kurze Beschreibungen, damit man die API leicht versteht und ausprobieren kann.

- [ ] Jeder Endpunkt hat eine Gruppe und eine kurze Beschreibung
- [ ] Die Felder der Anfragen haben Beispielwerte

## M5 Emulation, CI, README (bis 31.12.2026)

### #17 Emulator (ca. 3 h)
Erzeugt ein paar Minuten lang zufällige Aufträge, pickt und bestätigt sie.

- [ ] Die Endpunkte für Start, Stopp und Status funktionieren
- [ ] Manche Artikel werden viel öfter bestellt als andere
- [ ] Abgelehnte Aufträge werden gezählt und es läuft weiter
- [ ] Ein zweiter Start während des Laufs gibt 409

### #18 GitLab CI pipeline (ca. 1.5 h)
Bei jedem Push wird gebaut und getestet, mit PostgreSQL als Service.

- [ ] Die Pipeline ist grün auf GitLab
- [ ] Keine echten Passwörter im Repo

### #19 Missing tests and cleanup (ca. 1.5 h)
Ich ergänze fehlende Tests und lösche Code, den ich nicht benutze.

- [ ] Jeder wichtige Endpunkt hat mindestens einen Integrationstest
- [ ] `mvn verify` ist grün
- [ ] Kommentare sind kurz und erklären warum

### #20 README with screenshots (ca. 2 h)
Ich schreibe die README.

- [ ] Was es ist, warum ich es gebaut habe, wie man es startet, was ich verbessern würde
- [ ] Screenshots von Dashboard, Swagger und Pipeline
- [ ] Die Startschritte funktionieren auf einem frischen Klon

## Wie ich arbeite

Ich mache immer nur ein Issue auf einmal und schließe es erst, wenn alle Haken gesetzt sind. Nach jedem fertigen Issue pushe ich, damit man in GitLab den echten Fortschritt sieht.

Falls M3 bis zum Termin nicht fertig ist, streiche ich in dieser Reihenfolge: zuerst den Excel-Export, dann #12 (Lagerplatz-Vorschläge), dann die Swagger-Beispiele aus #16 und das Styling vom Dashboard.
