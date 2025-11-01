package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

interface NearestAvailableSlotReserver {
    SlotId reserveNearestAvailableSlot(UserId userId, @Nullable LocalDateTime preferredStartTime)
            throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException;

    @Service
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    @ConditionalOnProperty(name = "application.reserve.concurrency-control", havingValue = "pessimisticLock")
    class PessimisticLockNearestAvailableSlotReserver implements NearestAvailableSlotReserver {
        private final Clock clock;
        private final SlotRepository slotRepository;
        private final UserAvailabilityValidator userAvailabilityValidator;

        @Override
        @Transactional
        public SlotId reserveNearestAvailableSlot(final UserId userId, final @Nullable LocalDateTime preferredStartTime)
                throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException {
            userAvailabilityValidator.guardAgainstNotAvailableUser(userId);

            final var effectiveStartTime = preferredStartTime != null ? preferredStartTime : LocalDateTime.now(clock);
            final var slot = getNearestAvailableSlot(effectiveStartTime);

            slot.reserve(userId);
            slotRepository.save(slot);
            return slot.getId();
        }

        private Slot getNearestAvailableSlot(final LocalDateTime preferredStartTime) throws NoAvailableSlotException {
            return slotRepository
                    .findFirstByStartTimeGreaterThanEqualAndReservedFalseOrderByStartTimeAsc(preferredStartTime)
                    .orElseThrow(() -> new NoAvailableSlotException(preferredStartTime));
        }
    }

    @Service
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    @ConditionalOnProperty(name = "application.reserve.concurrency-control", havingValue = "atomicUpdate")
    class AtomicUpdateNearestAvailableSlotReserver implements NearestAvailableSlotReserver {
        private static final String UPDATE = """
UPDATE Slot s SET s.reserved = TRUE WHERE s.id = :slotId AND s.reserved = FALSE
""";
        private static final String SELECT = """
SELECT s FROM Slot s WHERE s.startTime >= :startTime AND s.reserved = FALSE ORDER BY s.startTime ASC
""";

        private final Clock clock;
        private final EntityManager entityManager;
        private final SlotRepository slotRepository;
        private final UserAvailabilityValidator userAvailabilityValidator;

        @Override
        @Transactional
        public SlotId reserveNearestAvailableSlot(final UserId userId, final @Nullable LocalDateTime preferredStartTime)
                throws UserAvailabilityValidator.UserAvailableException, NoAvailableSlotException {
            userAvailabilityValidator.guardAgainstNotAvailableUser(userId);

            final var effectiveStartTime = preferredStartTime != null ? preferredStartTime : LocalDateTime.now(clock);
            final var slot = getNearestAvailableSlot(effectiveStartTime);

            final int updated = entityManager
                    .createQuery(UPDATE)
                    .setParameter("slotId", slot.getId())
                    .executeUpdate();
            if (updated == 0) throw new NoAvailableSlotException(effectiveStartTime);

            slot.reserve(userId);
            slotRepository.save(slot);
            return slot.getId();
        }

        private Slot getNearestAvailableSlot(final LocalDateTime preferredStartTime) throws NoAvailableSlotException {
            final var slots = entityManager
                    .createQuery(SELECT, Slot.class)
                    .setParameter("startTime", preferredStartTime)
                    .setMaxResults(1)
                    .getResultList();
            if (slots.isEmpty()) throw new NoAvailableSlotException(preferredStartTime);

            return slots.getFirst();
        }
    }
}
