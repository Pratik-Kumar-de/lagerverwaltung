package de.lagerverwaltung.controller;

import de.lagerverwaltung.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Export")
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService service;

    public ExportController(ExportService service) {
        this.service = service;
    }

    @Operation(summary = "Bestand als CSV")
    @GetMapping("/stock.csv")
    public ResponseEntity<byte[]> stock() {
        return download("bestand.csv", service.stockCsv());
    }

    @Operation(summary = "Pickliste als CSV")
    @GetMapping("/pick-lists/{id}.csv")
    public ResponseEntity<byte[]> pickList(@PathVariable Long id) {
        return download("pickliste-" + id + ".csv", service.pickListCsv(id));
    }

    // attachment: Browser speichert die Datei statt sie anzuzeigen
    private ResponseEntity<byte[]> download(String fileName, String csv) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
