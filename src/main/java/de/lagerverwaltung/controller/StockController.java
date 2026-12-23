package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.MovementResponse;
import de.lagerverwaltung.dto.StockRequest;
import de.lagerverwaltung.dto.StockResponse;
import de.lagerverwaltung.service.StockService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/stock")
    public StockResponse putIn(@Valid @RequestBody StockRequest request) {
        return service.putIn(request);
    }

    @GetMapping("/stock")
    public List<StockResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/movements")
    public List<MovementResponse> findMovements() {
        return service.findMovements();
    }
}
