package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
