package de.lagerverwaltung.dto;

import java.time.Instant;
import java.util.List;

public record KpiResponse(List<HourCount> ordersPerHour, OrderCount orders, List<LowStock> lowStock,
        List<ZoneFill> zones, List<TopArticle> topArticles) {

    public record HourCount(Instant hour, long orders) {
    }

    public record OrderCount(long open, long finished) {
    }

    public record LowStock(String sku, String name, long available) {
    }

    // Füllstand = belegte Plätze durch alle Plätze
    public record ZoneFill(String zone, long used, long total, double percent) {
    }

    public record TopArticle(String sku, String name, long orderLines) {
    }
}
