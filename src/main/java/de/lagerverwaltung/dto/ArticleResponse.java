package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.Article;

// nicht das Entity zurückgeben, sonst hängt die API an der Tabelle
public record ArticleResponse(Long id, String sku, String name) {

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(article.getId(), article.getSku(), article.getName());
    }
}
