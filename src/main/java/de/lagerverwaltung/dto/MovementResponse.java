package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.MovementType;
import de.lagerverwaltung.model.StockMovement;
import java.time.Instant;

public record MovementResponse(Long id, MovementType type, String sku, String location, int quantity,
        String performedBy, Long orderId, Instant createdAt) {

    public static MovementResponse from(StockMovement movement) {
        // beim Einlagern ist order null
        Long orderId = movement.getOrder() == null ? null : movement.getOrder().getId();
        return new MovementResponse(movement.getId(), movement.getType(), movement.getArticle().getSku(),
                movement.getLocation().getCode(), movement.getQuantity(), movement.getPerformedBy(), orderId,
                movement.getCreatedAt());
    }
}
