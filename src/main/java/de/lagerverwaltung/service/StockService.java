package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.MovementResponse;
import de.lagerverwaltung.dto.StockRequest;
import de.lagerverwaltung.dto.StockResponse;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.MovementType;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StockMovement;
import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockMovementRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockRepository stocks;
    private final StockMovementRepository movements;
    private final ArticleRepository articles;
    private final StorageLocationRepository locations;

    public StockService(StockRepository stocks, StockMovementRepository movements,
            ArticleRepository articles, StorageLocationRepository locations) {
        this.stocks = stocks;
        this.movements = movements;
        this.articles = articles;
        this.locations = locations;
    }

    // eine Transaktion: Bestand und Historie nur zusammen
    @Transactional
    public StockResponse putIn(StockRequest request) {
        Article article = articles.findById(request.articleId())
                .orElseThrow(() -> new NotFoundException("Artikel nicht gefunden: " + request.articleId()));
        StorageLocation location = locations.findById(request.locationId())
                .orElseThrow(() -> new NotFoundException("Lagerplatz nicht gefunden: " + request.locationId()));

        // liegt der Artikel schon im Fach, nur Menge erhöhen
        Stock stock = stocks.findByArticleAndLocation(article, location)
                .orElseGet(() -> stocks.save(new Stock(article, location, 0)));
        stock.add(request.quantity());

        movements.save(new StockMovement(article, location, null, MovementType.PUT_IN,
                request.quantity(), request.performedBy()));
        return StockResponse.from(stock);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> findAll() {
        return stocks.findAll(Sort.by("article.sku", "id")).stream().map(StockResponse::from).toList();
    }

    // neueste zuerst
    @Transactional(readOnly = true)
    public List<MovementResponse> findMovements() {
        return movements.findAll(Sort.by(Sort.Direction.DESC, "createdAt", "id")).stream()
                .map(MovementResponse::from)
                .toList();
    }
}
