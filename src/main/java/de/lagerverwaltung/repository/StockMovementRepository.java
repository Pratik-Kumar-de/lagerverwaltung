package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.StockMovement;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Override
    @EntityGraph(attributePaths = {"article", "location"})
    List<StockMovement> findAll(Sort sort);
}
