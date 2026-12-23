package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.Stock;

public record StockResponse(Long id, String sku, String name, String location,
        int quantity, int reserved, int available) {

    public static StockResponse from(Stock stock) {
        return new StockResponse(stock.getId(), stock.getArticle().getSku(), stock.getArticle().getName(),
                stock.getLocation().getCode(), stock.getQuantity(), stock.getReserved(), stock.getAvailable());
    }
}
