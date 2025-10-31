package ir.guru.reservation.reservation;

import ir.guru.reservation.slot.AvailableSlot;

import java.time.LocalDateTime;

public record SlotXerox(Long slotId, LocalDateTime startTime, LocalDateTime endTime) {

    public static SlotXerox from(AvailableSlot slot) {
        return new SlotXerox(slot.identifier(), slot.startTimeValue(), slot.endTimeValue());
    }
}
