package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.KpiResponse;
import de.lagerverwaltung.service.KpiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auswertung")
@RestController
@RequestMapping("/api/kpis")
public class KpiController {

    private final KpiService service;

    public KpiController(KpiService service) {
        this.service = service;
    }

    // Grenze für "knapp" kann man beim Aufruf ändern
    @Operation(summary = "Alle Kennzahlen")
    @GetMapping
    public KpiResponse collect(@RequestParam(defaultValue = "10") @Min(0) int lowStockLimit) {
        return service.collect(lowStockLimit);
    }
}
