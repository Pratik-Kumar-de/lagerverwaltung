package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Spring baut die Abfrage aus dem Methodennamen
    boolean existsBySku(String sku);
}
