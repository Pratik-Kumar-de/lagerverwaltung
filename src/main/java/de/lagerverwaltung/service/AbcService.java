package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.AbcResponse;
import de.lagerverwaltung.model.AbcClass;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.repository.ArticleCount;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.StockRepository;
import de.lagerverwaltung.repository.StorageLocationRepository;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbcService {

    private final ArticleRepository articles;
    private final StockRepository stocks;
    private final StorageLocationRepository locations;
    private final AbcClassifier classifier;

    public AbcService(ArticleRepository articles, StockRepository stocks,
            StorageLocationRepository locations, AbcClassifier classifier) {
        this.articles = articles;
        this.stocks = stocks;
        this.locations = locations;
        this.classifier = classifier;
    }

    @Transactional(readOnly = true)
    public AbcResponse analyse() {
        List<ArticleCount> counts = articles.countOrderLines();
        List<AbcClass> classes = classifier.classify(counts.stream().map(ArticleCount::getOrderLines).toList());
        long total = counts.stream().mapToLong(ArticleCount::getOrderLines).sum();

        List<AbcResponse.Item> items = new ArrayList<>();
        for (int i = 0; i < counts.size(); i++) {
            ArticleCount count = counts.get(i);
            // ohne Aufträge nicht durch 0 teilen, eine Nachkommastelle reicht
            double share = total == 0 ? 0 : Math.round(count.getOrderLines() * 1000.0 / total) / 10.0;
            items.add(new AbcResponse.Item(count.getSku(), count.getName(), count.getOrderLines(), share,
                    classes.get(i)));
        }
        return new AbcResponse(items, suggest(items));
    }

    private List<AbcResponse.Suggestion> suggest(List<AbcResponse.Item> items) {
        Deque<StorageLocation> free = new ArrayDeque<>(locations.findFreeInZoneA());
        List<AbcResponse.Suggestion> suggestions = new ArrayList<>();

        // items sind sortiert, der Bestseller bekommt den besten Platz
        for (AbcResponse.Item item : items) {
            if (item.abcClass() != AbcClass.A || free.isEmpty()) {
                continue;
            }
            List<Stock> filled = stocks.findFilledBySku(item.sku());
            // kein Bestand oder schon vorne: nichts zu tun
            if (filled.isEmpty() || filled.get(0).getLocation().getZone().equals("A")) {
                continue;
            }
            // poll nimmt den Platz raus, so wird er nicht zweimal vorgeschlagen
            suggestions.add(new AbcResponse.Suggestion(item.sku(), item.name(),
                    filled.get(0).getLocation().getCode(), free.poll().getCode()));
        }
        return suggestions;
    }
}
