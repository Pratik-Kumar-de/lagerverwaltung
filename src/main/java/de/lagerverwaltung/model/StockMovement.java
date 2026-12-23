package de.lagerverwaltung.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

// Historie, deshalb keine Setter
@Entity
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id")
    private StorageLocation location;

    // beim Einlagern gibt es keinen Auftrag
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    private int quantity;
    private String performedBy;
    private Instant createdAt;

    // braucht JPA zum Laden
    protected StockMovement() {
    }

    public StockMovement(Article article, StorageLocation location, CustomerOrder order, MovementType type, int quantity, String performedBy) {
        this.article = article;
        this.location = location;
        this.order = order;
        this.type = type;
        this.quantity = quantity;
        this.performedBy = performedBy;
        this.createdAt = Instant.now();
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

    public CustomerOrder getOrder() {
        return order;
    }

    public MovementType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
