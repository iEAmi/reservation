package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
class CancelReservationService {
    private final SlotRepository slotRepository;
    private final FindSlotsOperations findSlotsOperations;

    void cancelReservation(final SlotId slotId) throws SlotNotFoundException {
        final var slot = findSlotsOperations.requiredById(slotId);
        cancelReservation(slot);
    }

    void cancelReservation(final SlotId slotId, final UserId userId) throws ReservationNotFoundException {
        final var slot = findSlotsOperations.requiredUserReservation(slotId, userId);
        cancelReservation(slot);
    }

    private void cancelReservation(final Slot slot) {
        if (slot.isAvailable()) return;

        slot.cancelReservation();
        slotRepository.save(slot);
    }
}
