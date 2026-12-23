package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StorageLocation;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    // Zeile sperren (SELECT FOR UPDATE), sonst geht eine Menge verloren
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findByArticleAndLocation(Article article, StorageLocation location);

    // Artikel und Fach gleich mitladen, sonst N+1 Abfragen
    @Override
    @EntityGraph(attributePaths = {"article", "location"})
    List<Stock> findAll(Sort sort);
}
