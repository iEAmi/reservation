package ir.guru.reservation.slot;

import java.time.LocalDateTime;

public record SlotXerox(SlotId id, LocalDateTime startTime, LocalDateTime endTime, boolean reserved) {

    // TODO: write test
    static SlotXerox of(Slot slot) {
        return new SlotXerox(slot.getId(), slot.getStartTime(), slot.getEndTime(), slot.isReserved());
    }
}
