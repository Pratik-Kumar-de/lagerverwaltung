package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {
}
