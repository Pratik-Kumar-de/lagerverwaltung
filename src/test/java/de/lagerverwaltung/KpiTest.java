package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.lagerverwaltung.dto.KpiResponse;
import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import de.lagerverwaltung.service.KpiService;
import de.lagerverwaltung.service.OrderService;
import jakarta.persistence.EntityManager;
import java.util.List;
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
class KpiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private KpiService service;

    @Autowired
    private OrderService orders;

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private StockRepository stocks;

    @Autowired
    private StorageLocationRepository locations;

    @Autowired
    private EntityManager entityManager;

    // vorher/nachher vergleichen, dann stören andere Daten nicht
    @Test
    void newOrderShowsUpInTheNumbers() {
        Article article = articles.save(new Article("KPI-1", "Test"));
        stocks.save(new Stock(article, locations.findAll().get(0), 12));
        KpiResponse before = service.collect(10);

        orders.create(new OrderRequest("Kunde", "Test", List.of(new OrderLineRequest(article.getId(), 5))));
        // SQL sieht nur, was schon in der DB ist
        entityManager.flush();
        KpiResponse after = service.collect(10);

        assertEquals(before.orders().open() + 1, after.orders().open());
        assertEquals(24, after.ordersPerHour().size());
        assertEquals(sum(before) + 1, sum(after));
        // 12 - 5 reserviert = 7, also jetzt unter 10
        assertTrue(after.lowStock().stream().anyMatch(low -> low.sku().equals("KPI-1") && low.available() == 7));
        assertTrue(after.topArticles().stream().anyMatch(top -> top.sku().equals("KPI-1")));
    }

    @Test
    void endpointReturnsAllZones() throws Exception {
        mvc.perform(get("/api/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zones.length()").value(3))
                .andExpect(jsonPath("$.zones[0].zone").value("A"));
    }

    @Test
    void negativeLimitGives400() throws Exception {
        mvc.perform(get("/api/kpis?lowStockLimit=-1")).andExpect(status().isBadRequest());
    }

    private long sum(KpiResponse kpis) {
        return kpis.ordersPerHour().stream().mapToLong(KpiResponse.HourCount::orders).sum();
    }
}
