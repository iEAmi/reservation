package ir.guru.reservation.slot;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class SlotNotFoundException extends Exception {
    private final SlotId slotId;
}
