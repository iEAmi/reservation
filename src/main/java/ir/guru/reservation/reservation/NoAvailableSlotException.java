package ir.guru.reservation.reservation;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class NoAvailableSlotException extends Exception {
    private final LocalDateTime earliestStart;
}
