package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.AbcClass;
import java.util.List;

public record AbcResponse(List<Item> articles, List<Suggestion> suggestions) {

    // nur ein Vorschlag, umlagern muss ein Mensch
    public record Suggestion(String sku, String name, String currentLocation, String suggestedLocation) {
    }

    // share = Anteil an allen Positionen in Prozent
    public record Item(String sku, String name, long orderLines, double share, AbcClass abcClass) {
    }
}
