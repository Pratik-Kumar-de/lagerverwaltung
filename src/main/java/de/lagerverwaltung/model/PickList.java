package de.lagerverwaltung.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Pickliste, genau eine pro Auftrag
@Entity
public class PickList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Enumerated(EnumType.STRING)
    private PickListStatus status;

    private Instant createdAt;
    private Instant confirmedAt;

    // immer in Laufreihenfolge laden
    @OneToMany(mappedBy = "pickList", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<PickListItem> items = new ArrayList<>();

    // braucht JPA zum Laden
    protected PickList() {
    }

    public PickList(CustomerOrder order) {
        this.order = order;
        this.status = PickListStatus.OPEN;
        this.createdAt = Instant.now();
    }

    // position zählt einfach hoch
    public void addItem(Stock stock, int quantity) {
        items.add(new PickListItem(this, stock, quantity, items.size() + 1));
    }

    public void confirm() {
        status = PickListStatus.CONFIRMED;
        confirmedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public PickListStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public List<PickListItem> getItems() {
        return items;
    }
}
