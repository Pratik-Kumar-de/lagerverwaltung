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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmulationApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void statusWithoutStartIsNotRunning() throws Exception {
        mvc.perform(get("/api/emulation/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.running").value(false));
    }

    @Test
    void zeroOrdersPerMinuteGives400() throws Exception {
        mvc.perform(post("/api/emulation/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"durationMinutes\": 1, \"ordersPerMinute\": 0}"))
                .andExpect(status().isBadRequest());
    }
}
