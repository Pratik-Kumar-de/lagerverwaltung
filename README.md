# lagerverwaltung

Das ist mein Studienprojekt, eine kleine Lagerverwaltung. Ich wollte damit Java, Spring Boot und SQL üben. Mir war wichtig, dass es klein bleibt und ich den Code erklären kann.

Ich kann Artikel anlegen, Ware einlagern und Aufträge erstellen. Bei einem Auftrag wird der Bestand reserviert, danach bekomme ich eine Pickliste mit einem Weg durchs Lager. Später habe ich noch eine ABC-Analyse, ein Dashboard, einen CSV-Export und einen Emulator dazugebaut.

Mein Lager ist ausgedacht und hat 100 Plätze: 10 Gänge mit je 5 Regalen und 2 Ebenen. Zone A liegt vorne, B in der Mitte, C hinten.

![Dashboard](docs/dashboard.png)

Benutzt habe ich Java 21 mit Spring Boot 3, PostgreSQL 16, Maven, JUnit 5 und JaCoCo. Die Datenbank läuft mit Docker Compose, Swagger UI kommt von springdoc. Das Dashboard ist eine einzelne HTML-Seite mit JavaScript, ohne Framework.

## Starten

Dafür braucht man nur Docker.

```
docker compose up -d --build
```

Dann gibt es diese zwei Seiten:

```
http://localhost:8080/                        Dashboard
http://localhost:8080/swagger-ui/index.html   Swagger UI
```

Beim Start werden die Tabellen angelegt (`schema.sql`) und 50 Artikel mit Bestand eingefügt (`data.sql`). Stoppen kann man alles mit `docker compose down`. Mit `docker compose down -v` sind auch die Daten weg.

## Endpunkte

```
GET, POST  /api/articles                       Artikel
GET        /api/locations                      Lagerplätze
GET, POST  /api/stock                          Bestand ansehen, einlagern
GET        /api/movements                      was sich im Bestand geändert hat
GET, POST  /api/orders                         Aufträge
GET        /api/orders/{id}                    ein Auftrag
POST       /api/orders/{id}/pick-list          Pickliste erzeugen
GET        /api/pick-lists/{id}                Pickliste mit Weg
POST       /api/pick-lists/{id}/confirm        Picken bestätigen
GET        /api/abc-analysis                   ABC-Klassen und Vorschläge
GET        /api/kpis                           Kennzahlen
GET        /api/export/stock.csv               Bestand als CSV
GET        /api/export/pick-lists/{id}.csv     Pickliste als CSV
POST       /api/emulation/start                Emulator starten
POST       /api/emulation/stop                 Emulator stoppen
GET        /api/emulation/status               Stand vom Emulator
```

Wenn etwas nicht geht, kommt ein `ProblemDetail` zurück. Ist zum Beispiel nicht genug Bestand da, gibt es 409.

![Swagger UI](docs/swagger.png)

## Was mir wichtig war

Zwei Aufträge sollen nicht dieselbe Ware bekommen. Deshalb läuft ein Auftrag in einer Transaktion, und die Bestandszeilen werden mit `SELECT ... FOR UPDATE` gesperrt. Wenn bei einem Artikel zu wenig da ist, wird gar nichts gespeichert.

Die Pickliste sortiere ich als Schlangenlinie: im ersten Gang nach hinten, im nächsten wieder nach vorne. Das ist nur eine Heuristik. Sie findet nicht immer den kürzesten Weg, darum zeigt die Pickliste die Strecke vorher und nachher.

Bei der ABC-Analyse zähle ich, wie oft ein Artikel in Aufträgen vorkommt. A sind ungefähr die ersten 80 %, B die nächsten 15 %, der Rest ist C.

Den Code habe ich in Controller, Service und Repository aufgeteilt.

## Tests

Für die Tests braucht man Java 21 oder neuer, Maven und die laufende Datenbank.

```
docker compose up -d db
mvn clean verify
```

Die Tests haben eine eigene Datenbank (`lager_test`). Im Moment sind es 64 Testläufe. 10 davon sind derselbe Test mit zwei gleichzeitigen Aufträgen, weil so ein Fehler nicht jedes Mal auftritt.

JaCoCo zeigt 97,5 % bei den Zeilen und 89,0 % bei den Zweigen. Den Bericht findet man nach dem Build unter `target/site/jacoco/index.html`. GitLab CI baut das Projekt bei jedem Push und führt die Tests aus.

## Was fehlt

Es gibt keine Anmeldung. Der Name vom Mitarbeiter steht einfach in der Anfrage, sicher ist das nicht. Aufträge kann man auch nicht stornieren, und Retouren gibt es nicht.

Gepickt wird immer nur ein Auftrag auf einmal. Die Listen haben kein Paging, und exportieren kann man nur CSV, kein Excel-Format.

Der Emulator lagert keine Ware nach. Lässt man ihn länger laufen, werden deshalb immer mehr Aufträge abgelehnt.

Wenn ich eine Tabelle ändere, muss die Datenbank neu angelegt werden. Als Nächstes würde ich dafür Flyway ausprobieren.
