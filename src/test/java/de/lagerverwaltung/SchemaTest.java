package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

// auch bei einem Fehler im Java-Code darf nichts Falsches in die DB
@SpringBootTest
@ActiveProfiles("test")
@Transactional // Rollback, damit keine Testdaten bleiben
class SchemaTest {

    @Autowired
    private JdbcTemplate jdbc;

    // sku muss eindeutig bleiben
    @Test
    void sameSkuTwiceIsRejected() {
        String insert = "INSERT INTO article (sku, name) VALUES ('SCHEMA-1', 'Test')";
        jdbc.update(insert);

        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(insert));
    }

    // sonst verkaufen wir Ware, die es nicht gibt
    @Test
    void reservingMoreThanQuantityIsRejected() {
        Long articleId = jdbc.queryForObject(
                "INSERT INTO article (sku, name) VALUES ('SCHEMA-2', 'Test') RETURNING id", Long.class);
        Long locationId = jdbc.queryForObject(
                "INSERT INTO storage_location (zone, aisle, shelf, level) VALUES ('C', 99, 1, 1) RETURNING id",
                Long.class);

        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "INSERT INTO stock (article_id, location_id, quantity, reserved) VALUES (?, ?, 5, 6)",
                articleId, locationId));
    }
}
