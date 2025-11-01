package ir.guru.reservation.slot;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class NoAvailableSlotException extends Exception {
    private final LocalDateTime earliestStart;
}
