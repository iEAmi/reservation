package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class ReservationNotFoundException extends Exception {
    private final SlotId slotId;
    private final UserId userId;
}
