package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.StorageLocation;

public record LocationResponse(Long id, String zone, int aisle, int shelf, int level) {

    public static LocationResponse from(StorageLocation location) {
        return new LocationResponse(location.getId(), location.getZone(), location.getAisle(),
                location.getShelf(), location.getLevel());
    }
}
