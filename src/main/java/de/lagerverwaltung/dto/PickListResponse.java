package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.PickList;
import de.lagerverwaltung.model.PickListStatus;
import java.time.Instant;
import java.util.List;

// beide Wege, damit man sieht was das Sortieren bringt
public record PickListResponse(Long id, Long orderId, PickListStatus status, Instant createdAt,
        Instant confirmedAt, int distanceUnsorted, int distanceRoute, List<Item> items) {

    public record Item(int position, String sku, String name, String location, int quantity) {
    }

    public static PickListResponse from(PickList pickList, int distanceUnsorted, int distanceRoute) {
        List<Item> items = pickList.getItems().stream()
                .map(item -> new Item(item.getPosition(), item.getStock().getArticle().getSku(),
                        item.getStock().getArticle().getName(), item.getStock().getLocation().getCode(),
                        item.getQuantity()))
                .toList();
        return new PickListResponse(pickList.getId(), pickList.getOrder().getId(), pickList.getStatus(),
                pickList.getCreatedAt(), pickList.getConfirmedAt(), distanceUnsorted, distanceRoute, items);
    }
}
