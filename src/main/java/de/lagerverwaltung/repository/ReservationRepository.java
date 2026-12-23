package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Reservation;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // alle Reservierungen eines Auftrags, in Reihenfolge der Positionen
    @EntityGraph(attributePaths = {"stock", "stock.article", "stock.location"})
    List<Reservation> findByOrderLine_Order_IdOrderByOrderLine_IdAscIdAsc(Long orderId);
}
