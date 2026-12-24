package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private StockRepository stocks;

    @Autowired
    private StorageLocationRepository locations;

    private Long articleId;
    private Stock front;
    private Stock back;

    // gleicher Artikel vorne (A) und hinten (C), je 3 Stück
    @BeforeEach
    void createStock() {
        Article article = articles.save(new Article("ORDER-1", "Test"));
        articleId = article.getId();
        List<StorageLocation> all = locations.findAll(Sort.by("aisle", "shelf", "level"));
        back = stocks.save(new Stock(article, all.get(all.size() - 1), 3));
        front = stocks.save(new Stock(article, all.get(0), 3));
    }

    @Test
    void reservesFrontLocationFirst() throws Exception {
        order(line(articleId, 4))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.lines[0].quantity").value(4));

        assertEquals(3, front.getReserved());
        assertEquals(1, back.getReserved());
        mvc.perform(get("/api/movements")).andExpect(jsonPath("$[0].type").value("RESERVE"));
    }

    @Test
    void notEnoughStockGives409() throws Exception {
        order(line(articleId, 7))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Nicht genug Bestand für ORDER-1: angefragt 7, verfügbar 6"));
    }

    @Test
    void sameArticleTwiceGives400() throws Exception {
        order(line(articleId, 1) + "," + line(articleId, 1)).andExpect(status().isBadRequest());
    }

    @Test
    void unknownOrderGives404() throws Exception {
        mvc.perform(get("/api/orders/-1")).andExpect(status().isNotFound());
    }

    @Test
    void createdOrderCanBeRead() throws Exception {
        String body = order(line(articleId, 2)).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.id");

        mvc.perform(get("/api/orders/{id}", id)).andExpect(jsonPath("$.lines[0].sku").value("ORDER-1"));
        mvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id==%d)]".formatted(id)).exists());
    }

    private String line(Long article, int quantity) {
        return "{\"articleId\": %d, \"quantity\": %d}".formatted(article, quantity);
    }

    private ResultActions order(String lines) throws Exception {
        String json = "{\"customerName\": \"Kunde\", \"performedBy\": \"Test\", \"lines\": [" + lines + "]}";
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
