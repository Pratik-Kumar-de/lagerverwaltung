package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// ganzer Ablauf wie in echt, jeder Request hat seine eigene Transaktion
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PickingFlowTest {

    @Autowired
    private MockMvc mvc;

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
    void createStock() {
        Article article = articles.save(new Article("FLOW-1", "Test"));
        articleId = article.getId();
        stocks.save(new Stock(article, locations.findAll().get(0), 10));
    }

    // Reihenfolge wegen Foreign Keys
    @AfterEach
    void cleanUp() {
        String orderIds = "(SELECT id FROM customer_order WHERE customer_name = 'Flow')";
        jdbc.update("DELETE FROM pick_list_item WHERE pick_list_id IN "
                + "(SELECT id FROM pick_list WHERE order_id IN " + orderIds + ")");
        jdbc.update("DELETE FROM pick_list WHERE order_id IN " + orderIds);
        jdbc.update("DELETE FROM stock_movement WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM reservation WHERE order_line_id IN "
                + "(SELECT id FROM order_line WHERE article_id = ?)", articleId);
        jdbc.update("DELETE FROM order_line WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM customer_order WHERE customer_name = 'Flow'");
        jdbc.update("DELETE FROM stock WHERE article_id = ?", articleId);
        jdbc.update("DELETE FROM article WHERE id = ?", articleId);
    }

    @Test
    void orderPickListConfirm() throws Exception {
        int orderId = createdId(send("/api/orders", """
                {"customerName": "Flow", "performedBy": "Test",
                 "lines": [{"articleId": %d, "quantity": 4}]}
                """.formatted(articleId)));
        int pickListId = createdId(send("/api/orders/" + orderId + "/pick-list", ""));
        String confirm = "/api/pick-lists/" + pickListId + "/confirm";
        String worker = "{\"performedBy\": \"Test\"}";

        send(confirm, worker).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));
        assertStock(6, 0);
        assertEquals("DONE", jdbc.queryForObject(
                "SELECT status FROM customer_order WHERE id = ?", String.class, orderId));

        // zweites Mal: Fehler und Bestand bleibt gleich
        send(confirm, worker).andExpect(status().isConflict());
        assertStock(6, 0);
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM stock_movement WHERE type = 'PICK' AND article_id = ?",
                Integer.class, articleId));
    }

    private void assertStock(int quantity, int reserved) {
        assertEquals(quantity, jdbc.queryForObject(
                "SELECT quantity FROM stock WHERE article_id = ?", Integer.class, articleId));
        assertEquals(reserved, jdbc.queryForObject(
                "SELECT reserved FROM stock WHERE article_id = ?", Integer.class, articleId));
    }

    private ResultActions send(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private int createdId(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }
}
