# lagerverwaltung - Spec

## 1. Ziel

Ich will eine kleine Lagerverwaltung bauen. Sie kennt Artikel, Lagerplätze, Bestand und Kundenaufträge. Für Aufträge macht sie Picklisten mit einem sinnvollen Laufweg, und sie zeigt ein paar Kennzahlen (KPIs).

Es ist ein Studienprojekt, mit dem ich Java, Spring Boot und SQL lernen und zeigen will. Mir ist wichtig, dass es klein bleibt und ich jede Zeile erklären kann.

## 2. Wer es benutzt

Ich habe an zwei Personen gedacht. Der Lagerarbeiter lagert Ware ein, holt sich eine Pickliste, pickt und bestätigt. Die Schichtleitung legt Artikel und Aufträge an, schaut sich die Kennzahlen und die ABC-Analyse an und exportiert Listen.

Eine Anmeldung gibt es nicht. Der Name des Mitarbeiters steht in der Anfrage (`performedBy`), damit man in der Historie sieht, wer was gemacht hat. Sicher ist das nicht, für eine Demo reicht es.

## 3. Technik

Ich nehme Java 21 und Spring Boot 3 (web, data-jpa, validation), PostgreSQL 16 in Docker Compose, Maven und JUnit 5. Swagger UI kommt von springdoc-openapi. Den CSV-Export schreibe ich selbst, Excel (Apache POI) nur, wenn noch Zeit ist. Das Dashboard ist eine HTML-Seite mit normalem JavaScript.

PostgreSQL habe ich statt MariaDB gewählt, weil es Oracle ähnlicher ist. Es hat Sequences und Window Functions, und PL/pgSQL sieht so ähnlich aus wie PL/SQL.

Die Tabellen schreibe ich selbst in `schema.sql`, die Testdaten in `data.sql`. Hibernate prüft nur, ob die Entities zu den Tabellen passen.

## 4. Schichten

```
controller -> service -> repository -> database
```

Der Controller liest die Anfrage, prüft die Eingabe und schickt die Antwort. Fachregeln sollen dort nicht stehen. Die kommen mit den Transaktionen in den Service, so kann ich sie gut testen und der Emulator kann sie auch benutzen. Im Repository stehen die Abfragen, damit das SQL an einer Stelle ist.

Nach außen gibt die API kleine DTO-Records zurück und keine Entities. Dann kann ich die Datenbank ändern, ohne dass sich die API ändert.

## 5. Datenmodell

| Tabelle | Spalten | Regeln |
|---|---|---|
| article | id, sku, name | sku ist eindeutig |
| storage_location | id, zone, aisle, shelf, level | (zone, aisle, shelf, level) ist eindeutig |
| stock | id, article_id, location_id, quantity, reserved | (article, location) ist eindeutig, 0 ≤ reserved ≤ quantity |
| customer_order | id, customer_name, status, created_at, finished_at | status: NEW, PICKING, DONE |
| order_line | id, order_id, article_id, quantity | quantity > 0, jeder Artikel nur einmal pro Auftrag |
| reservation | id, order_line_id, stock_id, quantity | welcher Bestand für welche Position reserviert ist |
| pick_list | id, order_id, status, created_at, confirmed_at | eine pro Auftrag, status: OPEN, CONFIRMED |
| pick_list_item | id, pick_list_id, stock_id, quantity, position | position ist die Stelle in der Route |
| stock_movement | id, article_id, location_id, order_id, type, quantity, performed_by, created_at | type: PUT_IN, RESERVE, PICK. Es kommen nur Zeilen dazu, geändert wird nichts. |

Die Tabelle `reservation` brauche ich, weil eine Position aus mehreren Fächern reserviert werden kann. Die Pickliste muss wissen, aus welchen.

Verfügbar ist `quantity - reserved`.

## 6. Aufbau vom Lager

Es gibt 100 Plätze: 10 Gänge, 5 Regale pro Gang, 2 Ebenen pro Regal. Zone A sind die Gänge 1 bis 3 (vorne), Zone B die Gänge 4 bis 6, Zone C die Gänge 7 bis 10.

Jeder Weg beginnt und endet am Depot, das vorne neben Gang 1 liegt. Vorne und hinten gibt es je einen Quergang. Beim Laufweg zählt ein Regal als 1 und der Wechsel zum nächsten Gang als 3. Die Ebenen zählen nicht.

## 7. Funktionen und Akzeptanzkriterien

**F1 Setup und Testdaten.** `docker compose up` startet Datenbank und Anwendung. In der Datenbank sind 100 Plätze, 50 Artikel und etwas Bestand. Nach einem Neustart sind die Testdaten nicht doppelt.

**F2 Artikel.** Man kann einen Artikel anlegen und alle auflisten. Gibt es die sku schon, kommt 409. Bei leerer sku oder leerem Namen kommt 400.

**F3 Einlagern.** Der Bestand eines Artikels wird zu einem Platz dazugebucht, entweder als neue Zeile oder als höhere Menge. Menge 0 oder weniger gibt 400, ein unbekannter Artikel oder Platz 404. Dabei wird eine PUT_IN-Bewegung gespeichert.

**F4 Auftrag anlegen und reservieren.** Ein Auftrag hat einen Kundennamen und mindestens eine Position. Reserviert wird zuerst aus den vorderen Plätzen, auch aus mehreren. Kann eine Position nicht komplett reserviert werden, wird der ganze Auftrag mit 409 abgelehnt. In der Meldung stehen sku, angefragte und verfügbare Menge, und es wird nichts gespeichert. Jede Reservierung schreibt eine RESERVE-Bewegung. Zwei gleichzeitige Aufträge dürfen nicht dieselbe Ware reservieren (Row Lock in der Datenbank).

**F5 Pickliste und Route.** Jeder Auftrag kann eine Pickliste bekommen, ein zweiter Versuch gibt 409. Der Auftrag wechselt auf PICKING. Sortiert wird nach Zone, dann Gang. Im 1., 3. und jedem weiteren ungeraden besuchten Gang gehe ich die Regale hoch, im 2., 4. und so weiter runter (Schlangenroute). Die Antwort zeigt den Weg einmal in der Reihenfolge der Positionen und einmal in der Reihenfolge der Route. Die Schlangenroute ist eine einfache Regel und nicht immer der kürzeste Weg, deshalb zeige ich beide Zahlen so wie sie sind.

**F6 Picken bestätigen.** Beim Bestätigen gehen quantity und reserved runter, es werden PICK-Bewegungen gespeichert und der Auftrag wird DONE. Ein zweites Bestätigen gibt 409 und ändert nichts.

**F7 ABC-Analyse.** Eine SQL-Abfrage mit GROUP BY zählt die Auftragspositionen pro Artikel, auch Artikel mit 0. Nach Anzahl sortiert ist A ungefähr die ersten 80 % aller Picks, B die nächsten 15 % und C der Rest. Nie bestellte Artikel sind C, und ohne Aufträge ist alles C. Liegt ein A-Artikel nicht in Zone A, schlage ich einen freien Platz dort vor. Umgelagert wird nichts automatisch.

**F8 Kennzahlen und Dashboard.** Gezeigt werden neue Aufträge pro Stunde (letzte 24 Stunden), offene und fertige Aufträge, Warnungen bei knappem Bestand (verfügbar unter einer einstellbaren Grenze, Standard 10), der Füllstand pro Zone (belegte Plätze durch alle Plätze der Zone) und die Top 10 Artikel nach Anzahl der Positionen. Alles steht auf einer Dashboard-Seite, die sich selbst neu lädt.

**F9 Export.** Bestandsliste und Picklisten kann man als CSV herunterladen. Die Datei lässt sich in Excel richtig öffnen.

**F10 Swagger.** Alle Endpunkte stehen in Swagger UI und können dort ausprobiert werden.

**F11 Emulation.** Man startet sie mit Dauer und Aufträgen pro Minute, kann sie früher stoppen und den Status abfragen. Sie erzeugt zufällige Aufträge, wobei manche Artikel viel öfter vorkommen, und pickt und bestätigt sie danach. Dafür benutzt sie dieselben Services wie die REST API. Der Status zeigt angelegte, abgelehnte (zu wenig Bestand) und fertige Aufträge. Es läuft immer nur eine Emulation.

**F12 Tests, CI, README.** Unit-Tests für die Route und die ABC-Analyse, Integrationstests für die wichtigsten Endpunkte mit einem echten PostgreSQL. GitLab CI baut und testet bei jedem Push, ohne echte Passwörter im Repo. Die README ist auf Deutsch und erklärt den Start, hat Screenshots und sagt, was man noch besser machen könnte.

## 8. REST-Endpunkte

Rechts stehen die Fehlercodes, die vorkommen können.

```
POST  /api/articles                      Artikel anlegen             400, 409
GET   /api/articles                      Artikel auflisten
GET   /api/locations                     Lagerplätze auflisten
POST  /api/stock                         Ware einlagern              400, 404
GET   /api/stock                         Bestand auflisten
GET   /api/movements                     Historie
POST  /api/orders                        Auftrag und Reservierung    400, 404, 409
GET   /api/orders                        Aufträge auflisten
GET   /api/orders/{id}                   ein Auftrag mit Positionen  404
POST  /api/orders/{id}/pick-list         Pickliste erzeugen          404, 409
GET   /api/pick-lists/{id}               Pickliste anzeigen          404
POST  /api/pick-lists/{id}/confirm       Picken bestätigen           404, 409
GET   /api/abc-analysis                  ABC-Klassen und Vorschläge
GET   /api/kpis                          alle Kennzahlen
GET   /api/export/stock.csv              Bestand exportieren
GET   /api/export/pick-lists/{id}.csv    Pickliste exportieren       404
POST  /api/emulation/start               Emulation starten           400, 409
POST  /api/emulation/stop                Emulation stoppen
GET   /api/emulation/status              Status der Emulation
```

Fehler kommen im normalen `ProblemDetail`-Format von Spring als JSON.

## 9. Was ich nicht baue

Login und Rollen, Cloud, Microservices, Stornieren, Retouren, Chargen oder Ablaufdaten, Platzkapazitäten, mehrere Picker oder mehrere Aufträge auf einem Weg und echte Hardware wie Förderbänder oder Scanner lasse ich weg.
