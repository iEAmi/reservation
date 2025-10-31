package ir.guru.reservation.reservation;

import java.time.LocalDateTime;

public record ReservationXerox(
        Long reservationId, Long slotId, LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status) {

    static ReservationXerox from(Reservation reservation) {
        final var slot = reservation.getSlot();
        return new ReservationXerox(
                reservation.getId(),
                slot.identifier(),
                slot.startTimeValue(),
                slot.endTimeValue(),
                reservation.getStatus());
    }
}
