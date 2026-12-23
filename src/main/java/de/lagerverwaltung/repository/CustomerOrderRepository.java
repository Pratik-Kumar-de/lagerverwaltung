package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.CustomerOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    // Positionen gleich mitladen, sonst eine Abfrage pro Auftrag
    @Override
    @EntityGraph(attributePaths = {"lines", "lines.article"})
    List<CustomerOrder> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = {"lines", "lines.article"})
    Optional<CustomerOrder> findById(Long id);
}
