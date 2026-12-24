package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SwaggerTest {

    @Autowired
    private MockMvc mvc;

    // damit ein neuer Endpunkt nicht ohne Beschreibung bleibt
    @Test
    void everyEndpointHasGroupAndSummary() throws Exception {
        String json = mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> endpoints = JsonPath.read(json, "$.paths.*.*");

        assertFalse(endpoints.isEmpty());
        for (Map<String, Object> endpoint : endpoints) {
            assertNotNull(endpoint.get("summary"), endpoint.get("operationId").toString());
            // ohne @Tag heißt die Gruppe sonst z.B. "stock-controller"
            assertFalse(endpoint.get("tags").toString().contains("-controller"), endpoint.toString());
        }
    }
}
