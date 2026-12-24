package de.lagerverwaltung;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import de.lagerverwaltung.service.OrderService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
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
class PickListApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OrderService orders;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private StockRepository stocks;

    @Autowired
    private StorageLocationRepository locations;

    private Long orderId;

    // erste Position liegt hinten, zweite vorne
    @BeforeEach
    void createOrder() {
        List<StorageLocation> all = locations.findAll(Sort.by("aisle", "shelf", "level"));
        OrderLineRequest back = line("PICK-1", all.get(all.size() - 1));
        OrderLineRequest front = line("PICK-2", all.get(0));
        orderId = orders.create(new OrderRequest("Kunde", "Test", List.of(back, front))).id();
    }

    @Test
    void createsSortedPickList() throws Exception {
        mvc.perform(post("/api/orders/{id}/pick-list", orderId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items[0].sku").value("PICK-2"))
                .andExpect(jsonPath("$.items[0].position").value(1))
                .andExpect(jsonPath("$.items[1].sku").value("PICK-1"))
                .andExpect(jsonPath("$.distanceRoute").isNumber());

        mvc.perform(get("/api/orders/{id}", orderId)).andExpect(jsonPath("$.status").value("PICKING"));
    }

    // "vorher" muss die Reihenfolge vom Kunden sein, nicht nach id sortiert
    @Test
    void unsortedDistanceUsesOrderOfLines() throws Exception {
        List<StorageLocation> all = locations.findAll(Sort.by("aisle", "shelf", "level"));
        OrderLineRequest first = line("PICK-3", all.get(0));
        OrderLineRequest second = line("PICK-4", all.get(2));
        OrderLineRequest far = line("PICK-5", all.get(all.size() - 1));
        Long id = orders.create(new OrderRequest("Kunde", "Test", List.of(first, far, second))).id();

        mvc.perform(post("/api/orders/{id}/pick-list", id))
                .andExpect(jsonPath("$.distanceUnsorted").value(68))
                .andExpect(jsonPath("$.distanceRoute").value(66));
    }

    @Test
    void secondPickListGives409() throws Exception {
        mvc.perform(post("/api/orders/{id}/pick-list", orderId)).andExpect(status().isCreated());
        mvc.perform(post("/api/orders/{id}/pick-list", orderId)).andExpect(status().isConflict());
    }

    @Test
    void pickListCanBeReadAndExported() throws Exception {
        String body = mvc.perform(post("/api/orders/{id}/pick-list", orderId))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.id");

        mvc.perform(get("/api/pick-lists/{id}", id)).andExpect(jsonPath("$.items.length()").value(2));
        mvc.perform(get("/api/export/pick-lists/{id}.csv", id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PICK-2")));
    }

    @Test
    void unknownIdsGive404() throws Exception {
        mvc.perform(post("/api/orders/-1/pick-list")).andExpect(status().isNotFound());
        mvc.perform(get("/api/pick-lists/-1")).andExpect(status().isNotFound());
    }

    private OrderLineRequest line(String sku, StorageLocation location) {
        Article article = articles.save(new Article(sku, "Test"));
        stocks.save(new Stock(article, location, 5));
        return new OrderLineRequest(article.getId(), 1);
    }
}
