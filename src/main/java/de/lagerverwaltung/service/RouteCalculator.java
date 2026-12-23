package de.lagerverwaltung.service;

import de.lagerverwaltung.model.StorageLocation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Component;

// Wegberechnung ohne Datenbank, deshalb leicht zu testen
@Component
public class RouteCalculator {

    private static final int AISLE_DISTANCE = 3;
    // Quergang vorne ist bei 0, hinten eins nach dem letzten Regal
    private static final int BACK_AISLE = 6;

    // Schlangenlinie: 1. Gang hoch, 2. Gang runter, 3. wieder hoch ...
    public <T> List<T> sortSnake(List<T> items, Function<T, StorageLocation> locationOf) {
        Comparator<T> byAisle = Comparator
                .comparing((T item) -> locationOf.apply(item).getZone())
                .thenComparing(item -> locationOf.apply(item).getAisle());
        // nur Gänge zählen, in die man wirklich rein muss
        List<Integer> visitedAisles = items.stream()
                .sorted(byAisle)
                .map(item -> locationOf.apply(item).getAisle())
                .distinct()
                .toList();

        Comparator<T> byShelf = (first, second) -> {
            StorageLocation a = locationOf.apply(first);
            StorageLocation b = locationOf.apply(second);
            boolean up = visitedAisles.indexOf(a.getAisle()) % 2 == 0;
            return up ? Integer.compare(a.getShelf(), b.getShelf()) : Integer.compare(b.getShelf(), a.getShelf());
        };

        List<T> sorted = new ArrayList<>(items);
        sorted.sort(byAisle.thenComparing(byShelf));
        return sorted;
    }

    // Start und Ende ist das Depot: vorne (Regal 0) neben Gang 1
    public int distance(List<StorageLocation> route) {
        int total = 0;
        int aisle = 1;
        int shelf = 0;
        for (StorageLocation next : route) {
            total += walk(aisle, shelf, next.getAisle(), next.getShelf());
            aisle = next.getAisle();
            shelf = next.getShelf();
        }
        return total + walk(aisle, shelf, 1, 0);
    }

    private int walk(int fromAisle, int fromShelf, int toAisle, int toShelf) {
        if (fromAisle == toAisle) {
            return Math.abs(fromShelf - toShelf);
        }
        // Gang wechseln geht nur über vorne oder hinten, den kürzeren nehmen
        int overFront = fromShelf + toShelf;
        int overBack = (BACK_AISLE - fromShelf) + (BACK_AISLE - toShelf);
        return Math.abs(fromAisle - toAisle) * AISLE_DISTANCE + Math.min(overFront, overBack);
    }
}
