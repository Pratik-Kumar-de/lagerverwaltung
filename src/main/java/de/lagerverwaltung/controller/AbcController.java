package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.AbcResponse;
import de.lagerverwaltung.service.AbcService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auswertung")
@RestController
@RequestMapping("/api/abc-analysis")
public class AbcController {

    private final AbcService service;

    public AbcController(AbcService service) {
        this.service = service;
    }

    @Operation(summary = "ABC-Analyse mit Lagerplatz-Vorschlägen")
    @GetMapping
    public AbcResponse analyse() {
        return service.analyse();
    }
}
