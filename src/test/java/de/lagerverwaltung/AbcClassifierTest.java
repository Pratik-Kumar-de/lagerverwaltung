package de.lagerverwaltung;

import static de.lagerverwaltung.model.AbcClass.A;
import static de.lagerverwaltung.model.AbcClass.B;
import static de.lagerverwaltung.model.AbcClass.C;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.lagerverwaltung.service.AbcClassifier;
import java.util.List;
import org.junit.jupiter.api.Test;

class AbcClassifierTest {

    private final AbcClassifier classifier = new AbcClassifier();

    // genau bei 80 % beginnt B, genau bei 95 % beginnt C
    @Test
    void limitsAt80And95Percent() {
        assertEquals(List.of(A, A, B, C), classifier.classify(List.of(50L, 30L, 15L, 5L)));
    }

    @Test
    void justBelowTheLimitStaysInTheBetterClass() {
        assertEquals(List.of(A, A, B), classifier.classify(List.of(79L, 15L, 6L)));
    }

    @Test
    void onlyOneOrderedArticleIsA() {
        assertEquals(List.of(A, C), classifier.classify(List.of(7L, 0L)));
    }

    @Test
    void noOrdersMeansEverythingIsC() {
        assertEquals(List.of(C, C), classifier.classify(List.of(0L, 0L)));
    }
}
