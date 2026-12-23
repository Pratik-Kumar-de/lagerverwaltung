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
import org.springframework.data.jpa.repository.Query;

public interface StockRepository extends JpaRepository<Stock, Long> {

    // Zeile sperren (SELECT FOR UPDATE), sonst geht eine Menge verloren
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findByArticleAndLocation(Article article, StorageLocation location);

    // vorne zuerst (Zone A). FOR UPDATE OF s sperrt nur den Bestand,
    // mit den Lagerplätzen gesperrt gäbe es leicht Deadlocks
    @Query(value = """
            SELECT s.* FROM stock s
            JOIN storage_location l ON l.id = s.location_id
            WHERE s.article_id = :articleId
            ORDER BY l.zone, l.aisle, l.shelf, l.level
            FOR UPDATE OF s
            """, nativeQuery = true)
    List<Stock> findForReservation(Long articleId);

    // wo liegt der Artikel wirklich, vorderstes Fach zuerst
    @Query("""
            select s from Stock s join fetch s.location l
            where s.article.sku = :sku and s.quantity > 0
            order by l.zone, l.aisle, l.shelf, l.level
            """)
    List<Stock> findFilledBySku(String sku);

    // Artikel und Fach gleich mitladen, sonst N+1 Abfragen
    @Override
    @EntityGraph(attributePaths = {"article", "location"})
    List<Stock> findAll(Sort sort);
}
