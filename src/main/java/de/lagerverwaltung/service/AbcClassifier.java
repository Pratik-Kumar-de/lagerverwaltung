package de.lagerverwaltung.service;

import de.lagerverwaltung.model.AbcClass;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

// Grenzen ohne Datenbank, so kann ich sie einzeln testen
@Component
public class AbcClassifier {

    private static final int A_LIMIT = 80;
    private static final int B_LIMIT = 95;

    // counts müssen absteigend sortiert sein
    public List<AbcClass> classify(List<Long> counts) {
        long total = counts.stream().mapToLong(Long::longValue).sum();
        long before = 0;
        List<AbcClass> classes = new ArrayList<>();
        for (long count : counts) {
            classes.add(classOf(count, before, total));
            before += count;
        }
        return classes;
    }

    // es zählt der Anteil VOR dem Artikel, sonst wäre ein einziger Bestseller C
    private AbcClass classOf(long count, long before, long total) {
        if (count == 0) {
            return AbcClass.C;
        }
        // mal 100 statt teilen, damit es keine Rundungsfehler gibt
        if (before * 100 < total * A_LIMIT) {
            return AbcClass.A;
        }
        return before * 100 < total * B_LIMIT ? AbcClass.B : AbcClass.C;
    }
}
