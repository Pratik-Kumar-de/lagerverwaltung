package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SeedDataTest {

    @Autowired
    private JdbcTemplate jdbc;

    // zählt nur Testdaten, andere Tests legen eigene Zeilen an
    @Test
    void seedDataExistsOnlyOnce() {
        assertEquals(100, count("SELECT COUNT(*) FROM storage_location WHERE aisle <= 10"));
        assertEquals(30, count("SELECT COUNT(*) FROM storage_location WHERE zone = 'A' AND aisle <= 10"));
        assertEquals(50, count("SELECT COUNT(*) FROM article WHERE sku LIKE 'ART-%'"));
        assertEquals(50, count("SELECT COUNT(*) FROM stock s JOIN article a ON a.id = s.article_id "
                + "WHERE a.sku LIKE 'ART-%'"));
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
