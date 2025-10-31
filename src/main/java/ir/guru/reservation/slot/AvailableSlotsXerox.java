package ir.guru.reservation.slot;

import java.util.Set;

import static java.util.stream.Collectors.toSet;

public record AvailableSlotsXerox(Set<SlotXerox> slots) {

    static AvailableSlotsXerox fromEntities(Set<Slot> slots) {
        final var slotXeroxes = slots.stream().map(SlotXerox::of).collect(toSet());
        return new AvailableSlotsXerox(slotXeroxes);
    }
}
