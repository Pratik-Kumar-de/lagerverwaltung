package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.OrderStatus;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MappingTest {

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private CustomerOrderRepository orders;

    @Autowired
    private EntityManager entityManager;

    // validate prüft nur Spalten, die Beziehung teste ich selbst
    @Test
    void orderIsSavedWithItsLines() {
        Article article = articles.save(new Article("MAP-1", "Test"));
        CustomerOrder order = new CustomerOrder("Kunde");
        order.addLine(article, 3);
        Long id = orders.save(order).getId();

        // Cache leeren, damit wirklich aus der DB gelesen wird
        entityManager.flush();
        entityManager.clear();

        CustomerOrder loaded = orders.findById(id).orElseThrow();
        assertEquals(OrderStatus.NEW, loaded.getStatus());
        assertEquals(3, loaded.getLines().get(0).getQuantity());
        assertEquals("MAP-1", loaded.getLines().get(0).getArticle().getSku());
    }
}
