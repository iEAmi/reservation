package ir.guru.reservation.slot;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
interface AvailableSlotRepository extends CrudRepository<AvailableSlot, Long> {

    List<AvailableSlot> findTop20ByReservedFalseOrderByStartTimeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    Optional<AvailableSlot> findFirstByStartTimeGreaterThanEqualAndReservedFalseOrderByStartTimeAsc(
            LocalDateTime startTime);
}
