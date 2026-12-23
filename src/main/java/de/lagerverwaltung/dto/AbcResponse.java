package de.lagerverwaltung.dto;

import de.lagerverwaltung.model.AbcClass;
import java.util.List;

public record AbcResponse(List<Item> articles) {

    // share = Anteil an allen Positionen in Prozent
    public record Item(String sku, String name, long orderLines, double share, AbcClass abcClass) {
    }
}
