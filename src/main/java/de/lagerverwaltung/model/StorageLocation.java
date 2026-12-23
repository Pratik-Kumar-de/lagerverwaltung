package de.lagerverwaltung.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// ein Fach: Zone, Gang, Regal, Ebene
@Entity
public class StorageLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String zone;
    private int aisle;
    private int shelf;
    private int level;

    // braucht JPA zum Laden
    protected StorageLocation() {
    }

    public StorageLocation(String zone, int aisle, int shelf, int level) {
        this.zone = zone;
        this.aisle = aisle;
        this.shelf = shelf;
        this.level = level;
    }

    // kurzer Name wie A-1-3-2, lesbarer als die id
    public String getCode() {
        return zone + "-" + aisle + "-" + shelf + "-" + level;
    }

    public Long getId() {
        return id;
    }

    public String getZone() {
        return zone;
    }

    public int getAisle() {
        return aisle;
    }

    public int getShelf() {
        return shelf;
    }

    public int getLevel() {
        return level;
    }
}
