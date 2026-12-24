package de.lagerverwaltung;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class ArticleApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsArticle() throws Exception {
        postArticle("{\"sku\":\"API-1\",\"name\":\"Test\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void sameSkuGives409() throws Exception {
        postArticle("{\"sku\":\"ART-001\",\"name\":\"Doppelt\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void emptyFieldGives400() throws Exception {
        postArticle("{\"sku\":\"\",\"name\":\"Test\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsAllLocations() throws Exception {
        mvc.perform(get("/api/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].zone").value("A"));
    }

    @Test
    void listsArticlesSortedBySku() throws Exception {
        mvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("ART-001"));
    }

    private ResultActions postArticle(String json) throws Exception {
        return mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
