package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {
}
