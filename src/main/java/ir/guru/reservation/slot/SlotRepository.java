package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
interface SlotRepository extends CrudRepository<Slot, SlotId> {

    Optional<Slot> findByIdAndReservedTrueAndReservation_UserId(SlotId id, UserId reservationUserId);

    Set<Slot> findTop20ByReservedFalseOrderByStartTimeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    Optional<Slot> findFirstByStartTimeGreaterThanEqualAndReservedFalseOrderByStartTimeAsc(LocalDateTime startTime);
}
