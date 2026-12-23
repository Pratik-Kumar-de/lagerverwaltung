package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.LocationResponse;
import de.lagerverwaltung.repository.StorageLocationRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

    private final StorageLocationRepository locations;

    public LocationService(StorageLocationRepository locations) {
        this.locations = locations;
    }

    // sortiert wie man durchs Lager läuft
    public List<LocationResponse> findAll() {
        return locations.findAll(Sort.by("aisle", "shelf", "level")).stream()
                .map(LocationResponse::from)
                .toList();
    }
}
