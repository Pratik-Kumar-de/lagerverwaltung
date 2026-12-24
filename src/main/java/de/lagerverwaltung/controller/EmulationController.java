package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.EmulationRequest;
import de.lagerverwaltung.dto.EmulationStatus;
import de.lagerverwaltung.service.EmulationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Emulation")
@RestController
@RequestMapping("/api/emulation")
public class EmulationController {

    private final EmulationService service;

    public EmulationController(EmulationService service) {
        this.service = service;
    }

    @Operation(summary = "Emulation starten")
    @PostMapping("/start")
    public EmulationStatus start(@Valid @RequestBody EmulationRequest request) {
        return service.start(request);
    }

    @Operation(summary = "Emulation vorzeitig stoppen")
    @PostMapping("/stop")
    public EmulationStatus stop() {
        return service.stop();
    }

    @Operation(summary = "Stand der Emulation")
    @GetMapping("/status")
    public EmulationStatus status() {
        return service.status();
    }
}
