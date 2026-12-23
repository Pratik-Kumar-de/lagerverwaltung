package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.ArticleRequest;
import de.lagerverwaltung.dto.ArticleResponse;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.repository.ArticleRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ArticleService {

    private final ArticleRepository articles;

    public ArticleService(ArticleRepository articles) {
        this.articles = articles;
    }

    public ArticleResponse create(ArticleRequest request) {
        // vorher prüfen, damit die Meldung verständlich ist
        if (articles.existsBySku(request.sku())) {
            throw new ConflictException("SKU gibt es schon: " + request.sku());
        }
        Article article = articles.save(new Article(request.sku(), request.name()));
        return ArticleResponse.from(article);
    }

    public List<ArticleResponse> findAll() {
        return articles.findAll(Sort.by("sku")).stream().map(ArticleResponse::from).toList();
    }
}
