package ir.guru.reservation.slot;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FindSlotsOperations {
    private final SlotRepository slotRepository;

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "availableSlots")
    public AvailableSlotsXerox getAvailableSlots() {
        final var slots = slotRepository.findTop20ByReservedFalseOrderByStartTimeAsc();
        return AvailableSlotsXerox.fromEntities(slots);
    }
}
