package de.lagerverwaltung.repository;

import de.lagerverwaltung.model.PickList;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PickListRepository extends JpaRepository<PickList, Long> {

    // gesperrt, sonst bestätigen zwei Leute gleichzeitig die gleiche Liste
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PickList p where p.id = :id")
    Optional<PickList> findForConfirm(Long id);
}
