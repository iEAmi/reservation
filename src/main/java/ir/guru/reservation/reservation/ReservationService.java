package ir.guru.reservation.reservation;

import ir.guru.reservation.slot.AvailableSlotRepository;
import ir.guru.reservation.user.UserRepository;
import ir.guru.reservation.user.Username;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final Clock clock;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final AvailableSlotRepository availableSlotRepository;

    @Transactional
    @CacheEvict(cacheNames = {"availableSlots"}, allEntries = true)
    public ReservationXerox createReservation(final String username, @Nullable final LocalDateTime preferredStartTime)
            throws ReservationValidationException, NoAvailableSlotException {
        final var requestedUsername = Username.fromString(username);
        final var user = userRepository
                .findByUsername(requestedUsername)
                .orElseThrow(() -> new ReservationValidationException(username));

        final var effectiveStartTime = preferredStartTime != null ? preferredStartTime : LocalDateTime.now(clock);

        final var slot = availableSlotRepository
                .findFirstByStartTimeGreaterThanEqualAndReservedFalseOrderByStartTimeAsc(effectiveStartTime)
                .orElseThrow(() -> new NoAvailableSlotException(effectiveStartTime));

        slot.markReserved();
        final var reservation = reservationRepository.save(Reservation.create(user, slot));

        return ReservationXerox.from(reservation);
    }

    @Transactional
    @CacheEvict(cacheNames = {"availableSlots"},allEntries = true)
    public void cancelReservation(final Long reservationId, final String username) throws ReservationNotFoundException {
        final var reservation = reservationRepository
                .findByIdAndUserUsername(reservationId, Username.fromString(username))
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) return;

        reservation.getSlot().markAvailable();
        reservation.cancel();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "availableSlots")
    public AvailableSlotsXerox getUpcomingSlots() {
        return AvailableSlotsXerox.fromEntities(availableSlotRepository.findTop20ByReservedFalseOrderByStartTimeAsc());
    }
}
