package de.lagerverwaltung;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StockApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private StorageLocationRepository locations;

    private Long articleId;
    private Long locationId;

    // eigener Artikel, damit die Testdaten egal sind
    @BeforeEach
    void createArticle() {
        articleId = articles.save(new Article("STOCK-1", "Test")).getId();
        locationId = locations.findAll().get(0).getId();
    }

    @Test
    void secondPutInIncreasesQuantity() throws Exception {
        putIn(articleId, 5).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(5));
        putIn(articleId, 3).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(8));

        // neueste Bewegung steht oben
        mvc.perform(get("/api/movements"))
                .andExpect(jsonPath("$[0].type").value("PUT_IN"))
                .andExpect(jsonPath("$[0].sku").value("STOCK-1"))
                .andExpect(jsonPath("$[0].quantity").value(3));
    }

    @Test
    void unknownArticleGives404() throws Exception {
        putIn(-1L, 5).andExpect(status().isNotFound());
    }

    @Test
    void zeroQuantityGives400() throws Exception {
        putIn(articleId, 0).andExpect(status().isBadRequest());
    }

    @Test
    void listsStock() throws Exception {
        mvc.perform(get("/api/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].location").exists());
    }

    private ResultActions putIn(Long article, int quantity) throws Exception {
        String json = """
                {"articleId": %d, "locationId": %d, "quantity": %d, "performedBy": "Test"}
                """.formatted(article, locationId, quantity);
        return mvc.perform(post("/api/stock").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
