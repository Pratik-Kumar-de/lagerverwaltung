package de.lagerverwaltung.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// Menge von einem Artikel in einem Fach
@Entity
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id")
    private StorageLocation location;

    private int quantity;
    private int reserved;

    // braucht JPA zum Laden
    protected Stock() {
    }

    public Stock(Article article, StorageLocation location, int quantity) {
        this.article = article;
        this.location = location;
        this.quantity = quantity;
    }

    public void add(int amount) {
        quantity += amount;
    }

    public void reserve(int amount) {
        reserved += amount;
    }

    // Ware ist raus, also auch nicht mehr reserviert
    public void pick(int amount) {
        quantity -= amount;
        reserved -= amount;
    }

    // reservierte Ware darf kein zweiter Auftrag bekommen
    public int getAvailable() {
        return quantity - reserved;
    }

    public Long getId() {
        return id;
    }

    public Article getArticle() {
        return article;
    }

    public StorageLocation getLocation() {
        return location;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReserved() {
        return reserved;
    }
}
