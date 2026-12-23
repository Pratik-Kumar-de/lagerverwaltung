package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.OrderStatus;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, String customerName, OrderStatus status, Instant createdAt,
        Instant finishedAt, List<Line> lines) {

    public record Line(String sku, String name, int quantity) {
    }

    public static OrderResponse from(CustomerOrder order) {
        List<Line> lines = order.getLines().stream()
                .map(line -> new Line(line.getArticle().getSku(), line.getArticle().getName(), line.getQuantity()))
                .toList();
        return new OrderResponse(order.getId(), order.getCustomerName(), order.getStatus(),
                order.getCreatedAt(), order.getFinishedAt(), lines);
    }
}
