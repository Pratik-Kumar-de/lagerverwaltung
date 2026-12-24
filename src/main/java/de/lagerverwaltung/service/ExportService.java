package de.lagerverwaltung.service;

import java.util.List;
import org.springframework.stereotype.Service;

// nimmt die gleichen Daten wie die JSON-Endpunkte
@Service
public class ExportService {

    private final StockService stockService;
    private final PickListService pickListService;

    public ExportService(StockService stockService, PickListService pickListService) {
        this.stockService = stockService;
        this.pickListService = pickListService;
    }

    public String stockCsv() {
        List<List<Object>> rows = stockService.findAll().stream()
                .map(stock -> List.<Object>of(stock.sku(), stock.name(), stock.location(),
                        stock.quantity(), stock.reserved(), stock.available()))
                .toList();
        return CsvWriter.write(List.of("SKU", "Name", "Lagerplatz", "Menge", "Reserviert", "Verfügbar"), rows);
    }

    // Reihenfolge wie beim Laufen
    public String pickListCsv(Long id) {
        List<List<Object>> rows = pickListService.findById(id).items().stream()
                .map(item -> List.<Object>of(item.position(), item.location(), item.sku(), item.name(),
                        item.quantity()))
                .toList();
        return CsvWriter.write(List.of("Position", "Lagerplatz", "SKU", "Name", "Menge"), rows);
    }
}
