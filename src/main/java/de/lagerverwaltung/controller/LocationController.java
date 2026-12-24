package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.LocationResponse;
import de.lagerverwaltung.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Lagerplätze")
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    @Operation(summary = "Alle Lagerplätze auflisten")
    @GetMapping
    public List<LocationResponse> findAll() {
        return service.findAll();
    }
}
