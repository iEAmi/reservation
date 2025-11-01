package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
class ReserveNearestAvailableSlotService {
    private final Clock clock;
    private final FindSlotsOperations findSlotsOperations;
    private final SlotRepository slotRepository;
    private final UserAvailabilityValidator userAvailabilityValidator;

    @Transactional
    public SlotId reserveNearestAvailableSlot(final UserId userId, @Nullable final LocalDateTime preferredStartTime)
            throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException {
        userAvailabilityValidator.guardAgainstNotAvailableUser(userId);

        final var effectiveStartTime = preferredStartTime != null ? preferredStartTime : LocalDateTime.now(clock);
        final var slot = findSlotsOperations.requiredNearestAvailableSlot(effectiveStartTime);

        slot.reserve(userId);
        slotRepository.save(slot);
        return slot.getId();
    }
}
