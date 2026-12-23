package de.lagerverwaltung;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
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

    @Autowired
    private StockRepository stocks;

    @Autowired
    private StorageLocationRepository locations;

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

    // zwei A-Artikel hinten, einer schon vorne
    @Test
    void suggestsDifferentZoneALocationsOnlyForArticlesInTheBack() throws Exception {
        List<StorageLocation> all = locations.findAll(Sort.by("aisle", "shelf", "level"));
        orderedArticle("BACK-1", all.get(all.size() - 1));
        orderedArticle("BACK-2", all.get(all.size() - 2));
        orderedArticle("FRONT-1", all.get(1));

        String json = mvc.perform(get("/api/abc-analysis")).andReturn().getResponse().getContentAsString();

        List<String> skus = JsonPath.read(json, "$.suggestions[*].sku");
        List<String> places = JsonPath.read(json, "$.suggestions[*].suggestedLocation");
        assertEquals(List.of("BACK-1", "BACK-2"), skus);
        assertEquals(2, Set.copyOf(places).size());
        assertTrue(places.stream().allMatch(place -> place.startsWith("A-")));
    }

    // 3 gleich oft bestellte Artikel sind alle unter 80 %, also A
    private void orderedArticle(String sku, StorageLocation location) {
        Article article = articles.save(new Article(sku, "Test"));
        stocks.save(new Stock(article, location, 5));
        CustomerOrder order = new CustomerOrder("Kunde");
        order.addLine(article, 1);
        orders.saveAndFlush(order);
    }
}
