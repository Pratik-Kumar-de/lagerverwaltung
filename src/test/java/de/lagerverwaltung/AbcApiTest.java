package de.lagerverwaltung;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AbcApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private CustomerOrderRepository orders;

    // prüft vor allem die SQL-Abfrage, auch Artikel mit 0 müssen dabei sein
    @Test
    void countsOrderLinesPerArticle() throws Exception {
        Article often = articles.save(new Article("ABC-1", "Test"));
        articles.save(new Article("ABC-0", "Test"));
        for (int i = 0; i < 3; i++) {
            CustomerOrder order = new CustomerOrder("Kunde");
            order.addLine(often, 1);
            orders.saveAndFlush(order);
        }

        mvc.perform(get("/api/abc-analysis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.articles[?(@.sku=='ABC-1')].orderLines").value(contains(3)))
                .andExpect(jsonPath("$.articles[?(@.sku=='ABC-0')].orderLines").value(contains(0)))
                .andExpect(jsonPath("$.articles[?(@.sku=='ABC-0')].abcClass").value(contains("C")));
    }
}
