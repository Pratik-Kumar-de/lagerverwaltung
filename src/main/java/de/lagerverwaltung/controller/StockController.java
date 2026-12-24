package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.MovementResponse;
import de.lagerverwaltung.dto.StockRequest;
import de.lagerverwaltung.dto.StockResponse;
import de.lagerverwaltung.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Bestand")
@RestController
@RequestMapping("/api")
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @Operation(summary = "Ware in ein Fach einlagern")
    @PostMapping("/stock")
    public StockResponse putIn(@Valid @RequestBody StockRequest request) {
        return service.putIn(request);
    }

    @Operation(summary = "Bestand aller Fächer")
    @GetMapping("/stock")
    public List<StockResponse> findAll() {
        return service.findAll();
    }

    @Operation(summary = "Historie der Bewegungen, neueste zuerst")
    @GetMapping("/movements")
    public List<MovementResponse> findMovements() {
        return service.findMovements();
    }
}
