package de.lagerverwaltung.controller;

import de.lagerverwaltung.dto.ConfirmRequest;
import de.lagerverwaltung.dto.PickListResponse;
import de.lagerverwaltung.service.PickListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Picklisten")
@RestController
@RequestMapping("/api")
public class PickListController {

    private final PickListService service;

    public PickListController(PickListService service) {
        this.service = service;
    }

    @Operation(summary = "Pickliste für einen Auftrag erzeugen")
    @PostMapping("/orders/{id}/pick-list")
    @ResponseStatus(HttpStatus.CREATED)
    public PickListResponse create(@PathVariable Long id) {
        return service.create(id);
    }

    @Operation(summary = "Picken bestätigen und Bestand abbuchen")
    @PostMapping("/pick-lists/{id}/confirm")
    public PickListResponse confirm(@PathVariable Long id, @Valid @RequestBody ConfirmRequest request) {
        return service.confirm(id, request.performedBy());
    }

    @Operation(summary = "Pickliste mit Weg anzeigen")
    @GetMapping("/pick-lists/{id}")
    public PickListResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }
}
