package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.AbcResponse;
import de.lagerverwaltung.service.AbcService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/abc-analysis")
public class AbcController {

    private final AbcService service;

    public AbcController(AbcService service) {
        this.service = service;
    }

    @GetMapping
    public AbcResponse analyse() {
        return service.analyse();
    }
}
