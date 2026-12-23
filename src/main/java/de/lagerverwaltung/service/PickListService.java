package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.PickListResponse;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.OrderStatus;
import de.lagerverwaltung.model.PickList;
import de.lagerverwaltung.model.Reservation;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import de.lagerverwaltung.repository.PickListRepository;
import de.lagerverwaltung.repository.ReservationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickListService {

    private final PickListRepository pickLists;
    private final CustomerOrderRepository orders;
    private final ReservationRepository reservations;
    private final RouteCalculator routes;

    public PickListService(PickListRepository pickLists, CustomerOrderRepository orders,
            ReservationRepository reservations, RouteCalculator routes) {
        this.pickLists = pickLists;
        this.orders = orders;
        this.reservations = reservations;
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
