package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Article;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Spring baut die Abfrage aus dem Methodennamen
    boolean existsBySku(String sku);

    // LEFT JOIN, sonst fehlen Artikel ohne Bestellung
    @Query(value = """
            SELECT a.sku AS "sku", a.name AS "name", COUNT(ol.id) AS "orderLines"
            FROM article a
            LEFT JOIN order_line ol ON ol.article_id = a.id
            GROUP BY a.id, a.sku, a.name
            ORDER BY COUNT(ol.id) DESC, a.sku
            """, nativeQuery = true)
    List<ArticleCount> countOrderLines();
}
