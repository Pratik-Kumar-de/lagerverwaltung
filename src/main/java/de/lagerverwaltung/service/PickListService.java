package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.PickListResponse;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.MovementType;
import de.lagerverwaltung.model.OrderStatus;
import de.lagerverwaltung.model.PickList;
import de.lagerverwaltung.model.PickListItem;
import de.lagerverwaltung.model.PickListStatus;
import de.lagerverwaltung.model.Reservation;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StockMovement;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import de.lagerverwaltung.repository.PickListRepository;
import de.lagerverwaltung.repository.ReservationRepository;
import de.lagerverwaltung.repository.StockMovementRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickListService {

    private final PickListRepository pickLists;
    private final CustomerOrderRepository orders;
    private final ReservationRepository reservations;
    private final RouteCalculator routes;
    private final StockMovementRepository movements;
    private final EntityManager entityManager;

    public PickListService(PickListRepository pickLists, CustomerOrderRepository orders,
            ReservationRepository reservations, StockMovementRepository movements,
            EntityManager entityManager, RouteCalculator routes) {
        this.pickLists = pickLists;
        this.orders = orders;
        this.reservations = reservations;
        this.movements = movements;
        this.entityManager = entityManager;
        this.routes = routes;
    }

    @Transactional
    public PickListResponse create(Long orderId) {
        CustomerOrder order = orders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Auftrag nicht gefunden: " + orderId));
        // nur einmal pro Auftrag, sonst wird die Ware doppelt geholt
        if (order.getStatus() != OrderStatus.NEW) {
            throw new ConflictException("Für Auftrag " + orderId + " gibt es schon eine Pickliste");
        }

        PickList pickList = new PickList(order);
        // gepickt wird genau aus den reservierten Fächern
        List<Reservation> sorted = routes.sortSnake(
                reservations.findByOrderLine_Order_IdOrderByOrderLine_IdAscIdAsc(orderId),
                reservation -> reservation.getStock().getLocation());
        sorted.forEach(reservation -> pickList.addItem(reservation.getStock(), reservation.getQuantity()));

        order.startPicking();
        return toResponse(pickLists.save(pickList));
    }

    // eine Transaktion: Bestand, Historie und Status nur zusammen
    @Transactional
    public PickListResponse confirm(Long id, String performedBy) {
        PickList pickList = pickLists.findForConfirm(id)
                .orElseThrow(() -> new NotFoundException("Pickliste nicht gefunden: " + id));
        // zweimal bestätigen würde den Bestand doppelt abziehen
        if (pickList.getStatus() == PickListStatus.CONFIRMED) {
            throw new ConflictException("Pickliste " + id + " ist schon bestätigt");
        }

        CustomerOrder order = pickList.getOrder();
        // gleiche Sperr-Reihenfolge wie beim Auftrag (nach Artikel), sonst Deadlock
        pickList.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getStock().getArticle().getId()))
                .forEach(item -> pick(item, order, performedBy));

        pickList.confirm();
        order.finish();
        return toResponse(pickList);
    }

    private void pick(PickListItem item, CustomerOrder order, String performedBy) {
        Stock stock = item.getStock();
        // neu laden und sperren, ein anderer Auftrag kann gerade reservieren
        entityManager.refresh(stock, LockModeType.PESSIMISTIC_WRITE);
        stock.pick(item.getQuantity());
        movements.save(new StockMovement(stock.getArticle(), stock.getLocation(), order, MovementType.PICK,
                item.getQuantity(), performedBy));
    }

    @Transactional(readOnly = true)
    public PickListResponse findById(Long id) {
        return pickLists.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Pickliste nicht gefunden: " + id));
    }

    private PickListResponse toResponse(PickList pickList) {
        int unsorted = routes.distance(reservations.findByOrderLine_Order_IdOrderByOrderLine_IdAscIdAsc(pickList.getOrder().getId())
                .stream()
                .map(reservation -> reservation.getStock().getLocation())
                .toList());
        int route = routes.distance(pickList.getItems().stream()
                .map(item -> item.getStock().getLocation())
                .toList());
        return PickListResponse.from(pickList, unsorted, route);
    }
}
