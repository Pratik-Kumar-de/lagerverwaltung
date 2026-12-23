package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import de.lagerverwaltung.service.ConflictException;
import de.lagerverwaltung.service.OrderService;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

// ohne @Transactional, beide Threads brauchen eigene Transaktionen
@SpringBootTest
@ActiveProfiles("test")
class OrderConcurrencyTest {

    @Autowired
    private OrderService service;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private StockRepository stocks;

    @Autowired
    private StorageLocationRepository locations;

    @Autowired
    private JdbcTemplate jdbc;

    private Long articleId;

    @BeforeEach
    void createLastFivePieces() {
        Article article = articles.save(new Article("RACE-1", "Test"));
        articleId = article.getId();
        stocks.save(new Stock(article, locations.findAll().get(0), 5));
    }

    // hier wird wirklich gespeichert, also selbst aufräumen (Reihenfolge wegen Foreign Keys)
    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM stock_movement WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM reservation WHERE order_line_id IN "
                + "(SELECT id FROM order_line WHERE article_id = ?)", articleId);
        jdbc.update("DELETE FROM order_line WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM customer_order WHERE customer_name = 'Race'");
        jdbc.update("DELETE FROM stock WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM article WHERE id = ?", articleId);
    }

    // mehrmals, weil so ein Fehler nicht jedes Mal auftritt
    @RepeatedTest(10)
    void onlyOneOrderGetsTheLastPieces() throws Exception {
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = pool.submit(() -> tryOrder(start));
            Future<Boolean> second = pool.submit(() -> tryOrder(start));
            start.countDown(); // beide gleichzeitig los

            // genau einer darf gewinnen
            assertEquals(true, first.get() ^ second.get());
        }

        assertEquals(5, jdbc.queryForObject(
                "SELECT reserved FROM stock WHERE article_id = ?", Integer.class, articleId));
    }

    private boolean tryOrder(CountDownLatch start) throws InterruptedException {
        start.await();
        try {
            service.create(new OrderRequest("Race", "Test", List.of(new OrderLineRequest(articleId, 5))));
            return true;
        } catch (ConflictException e) {
            return false;
        }
    }
}
