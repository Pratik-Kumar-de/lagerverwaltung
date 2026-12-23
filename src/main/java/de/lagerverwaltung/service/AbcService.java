package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.AbcResponse;
import de.lagerverwaltung.model.AbcClass;
import de.lagerverwaltung.repository.ArticleCount;
import de.lagerverwaltung.repository.ArticleRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbcService {

    private final ArticleRepository articles;
    private final AbcClassifier classifier;

    public AbcService(ArticleRepository articles, AbcClassifier classifier) {
        this.articles = articles;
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
        return new AbcResponse(items);
    }
}
