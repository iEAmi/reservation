package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlotFacade {
    private final FindSlotsOperations findSlotsOperations;
    private final CancelReservationService cancelReservationService;
    private final ReserveNearestAvailableSlotService reserveNearestAvailableSlotService;

    public AvailableSlotsXerox getAvailableSlots() {
        final var slots = findSlotsOperations.getAvailableSlots();
        return AvailableSlotsXerox.fromEntities(slots);
    }

    public void cancelReservation(final SlotId slotId) throws SlotNotFoundException {
        cancelReservationService.cancelReservation(slotId);
    }

    public void cancelReservation(final SlotId slotId, final UserId userId) throws ReservationNotFoundException {
        cancelReservationService.cancelReservation(slotId, userId);
    }

    public SlotId reserveNearestAvailableSlot(final UserId userId, @Nullable final LocalDateTime preferredStartTime)
            throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException {
        return reserveNearestAvailableSlotService.reserveNearestAvailableSlot(userId, preferredStartTime);
    }
}
