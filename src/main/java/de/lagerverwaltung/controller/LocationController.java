package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.LocationResponse;
import de.lagerverwaltung.service.LocationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    @GetMapping
    public List<LocationResponse> findAll() {
        return service.findAll();
    }
}
