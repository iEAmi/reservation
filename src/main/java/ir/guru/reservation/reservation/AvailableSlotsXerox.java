package ir.guru.reservation.reservation;

import ir.guru.reservation.slot.AvailableSlot;

import java.util.List;

public record AvailableSlotsXerox(List<SlotXerox> slots) {

    static AvailableSlotsXerox fromEntities(List<AvailableSlot> slots) {
        return new AvailableSlotsXerox(slots.stream().map(SlotXerox::from).toList());
    }
}
