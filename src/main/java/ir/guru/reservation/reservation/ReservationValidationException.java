package ir.guru.reservation.reservation;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class ReservationValidationException extends Exception {
    private final String username;
}
