package de.lagerverwaltung.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Kundenauftrag
@Entity
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    @Enumerated(EnumType.STRING) // als Text, Zahlen wären beim Umsortieren falsch
    private OrderStatus status;

    private Instant createdAt;
    private Instant finishedAt;

    // cascade: Positionen werden mit dem Auftrag gespeichert
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();

    // braucht JPA zum Laden
    protected CustomerOrder() {
    }

    public CustomerOrder(String customerName) {
        this.customerName = customerName;
        this.status = OrderStatus.NEW;
        this.createdAt = Instant.now();
    }

    // setzt beide Seiten, sonst fehlt order_id
    public OrderLine addLine(Article article, int quantity) {
        OrderLine line = new OrderLine(this, article, quantity);
        lines.add(line);
        return line;
    }

    public void startPicking() {
        status = OrderStatus.PICKING;
    }

    public void finish() {
        status = OrderStatus.DONE;
        finishedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
