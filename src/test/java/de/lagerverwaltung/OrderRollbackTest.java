package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.service.ConflictException;
import de.lagerverwaltung.service.OrderService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

// ohne @Transactional, sonst sieht man den echten Rollback nicht
@SpringBootTest
@ActiveProfiles("test")
class OrderRollbackTest {

    @Autowired
    private OrderService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void rejectedOrderLeavesNothing() {
        // erste Position geht, zweite ist viel zu groß
        OrderRequest request = new OrderRequest("Rollback", "Test",
                List.of(new OrderLineRequest(id("ART-001"), 1), new OrderLineRequest(id("ART-002"), 9999)));

        assertThrows(ConflictException.class, () -> service.create(request));

        assertEquals(0, count("SELECT COUNT(*) FROM customer_order WHERE customer_name = 'Rollback'"));
        assertEquals(0, count("SELECT reserved FROM stock WHERE article_id = " + id("ART-001")));
    }

    private Long id(String sku) {
        return jdbc.queryForObject("SELECT id FROM article WHERE sku = ?", Long.class, sku);
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
