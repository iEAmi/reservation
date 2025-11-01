package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
class FindSlotsOperations {
    private final SlotRepository slotRepository;

    @Transactional(readOnly = true)
    Slot requiredById(final SlotId slotId) throws SlotNotFoundException {
        return slotRepository.findById(slotId).orElseThrow(() -> new SlotNotFoundException(slotId));
    }

    @Transactional(readOnly = true)
    Slot requiredUserReservation(final SlotId slotId, final UserId userId) throws ReservationNotFoundException {
        return slotRepository
                .findByIdAndReservedTrueAndReservation_UserId(slotId, userId)
                .orElseThrow(() -> new ReservationNotFoundException(slotId, userId));
    }

    Slot requiredNearestAvailableSlot(LocalDateTime startTime) throws NoAvailableSlotException {
        return slotRepository
                .findFirstByStartTimeGreaterThanEqualAndReservedFalseOrderByStartTimeAsc(startTime)
                .orElseThrow(() -> new NoAvailableSlotException(startTime));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "availableSlots")
    public Set<Slot> getAvailableSlots() {
        return slotRepository.findTop20ByReservedFalseOrderByStartTimeAsc();
    }
}
