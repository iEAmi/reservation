package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class ReserveNearestAvailableSlotService {
    private final NearestAvailableSlotReserver nearestAvailableSlotReserver;

    public SlotId reserveNearestAvailableSlot(final UserId userId, @Nullable final LocalDateTime preferredStartTime)
            throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException {
        return nearestAvailableSlotReserver.reserveNearestAvailableSlot(userId, preferredStartTime);
    }
}
