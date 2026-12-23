-- läuft bei jedem Start, deshalb überall IF NOT EXISTS

-- Artikel, sku nur einmal, damit es keine Verwechslung gibt
CREATE TABLE IF NOT EXISTS article (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku  VARCHAR(30)  NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

-- Lagerplätze, Zone A ist vorne (kurzer Weg)
CREATE TABLE IF NOT EXISTS storage_location (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    zone  VARCHAR(1) NOT NULL CHECK (zone IN ('A', 'B', 'C')),
    aisle INTEGER    NOT NULL CHECK (aisle > 0),
    shelf INTEGER    NOT NULL CHECK (shelf > 0),
    level INTEGER    NOT NULL CHECK (level > 0),
    -- jeden Platz gibt es nur einmal
    UNIQUE (zone, aisle, shelf, level)
);

-- Bestand: wie viel von einem Artikel an einem Platz liegt
CREATE TABLE IF NOT EXISTS stock (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id  BIGINT  NOT NULL REFERENCES article (id),
    location_id BIGINT  NOT NULL REFERENCES storage_location (id),
    quantity    INTEGER NOT NULL,
    reserved    INTEGER NOT NULL DEFAULT 0,
    -- sonst zwei Zeilen für das gleiche Fach
    UNIQUE (article_id, location_id),
    -- nicht mehr reservieren als auf Lager
    CHECK (reserved >= 0 AND reserved <= quantity)
);

-- Kundenauftrag ("order" geht nicht, ist ein SQL-Wort)
CREATE TABLE IF NOT EXISTS customer_order (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    status        VARCHAR(10)  NOT NULL CHECK (status IN ('NEW', 'PICKING', 'DONE')),
    created_at    TIMESTAMPTZ  NOT NULL,
    finished_at   TIMESTAMPTZ
);

-- Positionen, weil ein Auftrag mehrere Artikel haben kann
CREATE TABLE IF NOT EXISTS order_line (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id   BIGINT  NOT NULL REFERENCES customer_order (id),
    article_id BIGINT  NOT NULL REFERENCES article (id),
    quantity   INTEGER NOT NULL CHECK (quantity > 0),
    -- gleicher Artikel nicht doppelt, dann lieber Menge erhöhen
    UNIQUE (order_id, article_id)
);

-- merkt, aus welchem Fach reserviert wurde (kann auf mehrere verteilt sein)
CREATE TABLE IF NOT EXISTS reservation (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_line_id BIGINT  NOT NULL REFERENCES order_line (id),
    stock_id      BIGINT  NOT NULL REFERENCES stock (id),
    quantity      INTEGER NOT NULL CHECK (quantity > 0)
);

-- Pickliste für den Lagerarbeiter
CREATE TABLE IF NOT EXISTS pick_list (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- UNIQUE: sonst wird ein Auftrag zweimal gepickt
    order_id     BIGINT      NOT NULL UNIQUE REFERENCES customer_order (id),
    status       VARCHAR(10) NOT NULL CHECK (status IN ('OPEN', 'CONFIRMED')),
    created_at   TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ
);

-- Zeilen der Pickliste, position = Reihenfolge beim Laufen
CREATE TABLE IF NOT EXISTS pick_list_item (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pick_list_id BIGINT  NOT NULL REFERENCES pick_list (id),
    stock_id     BIGINT  NOT NULL REFERENCES stock (id),
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    position     INTEGER NOT NULL CHECK (position > 0),
    UNIQUE (pick_list_id, position)
);

-- Historie, nur neue Zeilen, damit man später alles nachsehen kann
CREATE TABLE IF NOT EXISTS stock_movement (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id   BIGINT       NOT NULL REFERENCES article (id),
    location_id  BIGINT       NOT NULL REFERENCES storage_location (id),
    order_id     BIGINT REFERENCES customer_order (id),
    type         VARCHAR(10)  NOT NULL CHECK (type IN ('PUT_IN', 'RESERVE', 'PICK')),
    quantity     INTEGER      NOT NULL CHECK (quantity > 0),
    performed_by VARCHAR(100) NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL
);

-- PostgreSQL macht für Foreign Keys keinen Index von selbst
CREATE INDEX IF NOT EXISTS idx_order_line_article ON order_line (article_id);
CREATE INDEX IF NOT EXISTS idx_reservation_order_line ON reservation (order_line_id);
CREATE INDEX IF NOT EXISTS idx_order_status ON customer_order (status);
CREATE INDEX IF NOT EXISTS idx_movement_article ON stock_movement (article_id);
