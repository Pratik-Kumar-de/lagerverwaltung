package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.lagerverwaltung.model.StorageLocation;
import de.lagerverwaltung.service.RouteCalculator;
import java.util.List;
import org.junit.jupiter.api.Test;

// ohne Spring und DB, läuft sofort
class RouteCalculatorTest {

    private final RouteCalculator routes = new RouteCalculator();

    @Test
    void secondAisleIsWalkedBackwards() {
        List<StorageLocation> items = List.of(at(2, 1), at(1, 4), at(2, 5), at(1, 2));

        List<String> codes = routes.sortSnake(items, location -> location).stream()
                .map(StorageLocation::getCode)
                .toList();

        assertEquals(List.of("A-1-2-1", "A-1-4-1", "A-2-5-1", "A-2-1-1"), codes);
    }

    // zählt der besuchte Gang, nicht die Gangnummer
    @Test
    void skippedAisleDoesNotChangeDirection() {
        List<StorageLocation> items = List.of(at(1, 1), at(3, 1), at(3, 5));

        assertEquals("A-3-5-1", routes.sortSnake(items, location -> location).get(1).getCode());
    }

    @Test
    void distanceStartsAndEndsAtDepot() {
        // 3 hin und 3 zurück
        assertEquals(6, routes.distance(List.of(at(1, 3))));
        assertEquals(0, routes.distance(List.of()));
    }

    @Test
    void changesAisleOverTheBackIfShorter() {
        // 5 bis Gang 1 Regal 5, hinten rüber 3+2, zurück 3+5
        assertEquals(18, routes.distance(List.of(at(1, 5), at(2, 5))));
    }

    @Test
    void sortingMakesThisRouteShorter() {
        List<StorageLocation> unsorted = List.of(at(3, 1), at(1, 1), at(3, 2), at(1, 2));

        int before = routes.distance(unsorted);
        int after = routes.distance(routes.sortSnake(unsorted, location -> location));

        assertEquals(36, before);
        assertEquals(20, after);
    }

    private StorageLocation at(int aisle, int shelf) {
        return new StorageLocation("A", aisle, shelf, 1);
    }
}
