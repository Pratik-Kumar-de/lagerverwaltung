package de.lagerverwaltung.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// eine Zeile: aus welchem Fach wie viel holen
@Entity
public class PickListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pick_list_id")
    private PickList pickList;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    private int quantity;
    private int position;

    // braucht JPA zum Laden
    protected PickListItem() {
    }

    public PickListItem(PickList pickList, Stock stock, int quantity, int position) {
        this.pickList = pickList;
        this.stock = stock;
        this.quantity = quantity;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public PickList getPickList() {
        return pickList;
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPosition() {
        return position;
    }
}
