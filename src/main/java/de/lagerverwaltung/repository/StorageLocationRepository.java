package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.StorageLocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {

    // frei = nichts drin, leere Bestandszeilen zählen nicht. Nah am Depot zuerst
    @Query("""
            select l from StorageLocation l
            where l.zone = 'A'
              and not exists (select s from Stock s where s.location = l and s.quantity > 0)
            order by l.aisle, l.shelf, l.level
            """)
    List<StorageLocation> findFreeInZoneA();
}
