package de.lagerverwaltung;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExportApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void stockIsDownloadedAsCsv() throws Exception {
        mvc.perform(get("/api/export/stock.csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("bestand.csv")))
                .andExpect(content().string(containsString("ART-001;Schraube M4;A-1-1-1")));
    }

    // Umlaute müssen als UTF-8 rausgehen
    @Test
    void umlautsStayCorrect() throws Exception {
        mvc.perform(get("/api/export/stock.csv"))
                .andExpect(content().encoding(StandardCharsets.UTF_8))
                .andExpect(content().string(containsString("Türgriff")));
    }

    @Test
    void unknownPickListGives404() throws Exception {
        mvc.perform(get("/api/export/pick-lists/-1.csv")).andExpect(status().isNotFound());
    }
}
