package ir.guru.reservation.slot;

import static java.util.stream.Collectors.toSet;

import java.util.Set;

public record AvailableSlotsXerox(Set<SlotXerox> slots) {

    // TODO: write test
    static AvailableSlotsXerox fromEntities(Set<Slot> slots) {
        final var slotXeroxes = slots.stream().map(SlotXerox::of).collect(toSet());
        return new AvailableSlotsXerox(slotXeroxes);
    }
}
