package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import ir.guru.reservation.user.UserId;
import java.time.LocalDateTime;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

final class SlotTest {

    @Test
    void reserveCreatesReservationAndMarksAsReserved() {
        final LocalDateTime start = LocalDateTime.now();
        final Slot slot = Slot.newAvailable(start, start.plusHours(1));
        final SlotId slotId = SlotId.fromLong(1L);
        setField(slot, "id", slotId);
        final UserId userId = Instancio.create(UserId.class);

        slot.reserve(userId);

        assertThat(slot.isAvailable()).isFalse();
        final Reservation reservation = (Reservation) getField(slot, "reservation");
        assertThat(reservation).isNotNull();
        assertThat(reservation.getUserId()).isEqualTo(userId);
        assertThat(reservation.getSlot()).isEqualTo(slot);
    }

    @Test
    void cancelReservationClearsReservationState() {
        final Slot slot =
                Slot.newAvailable(LocalDateTime.now(), LocalDateTime.now().plusHours(1));
        setField(slot, "id", SlotId.fromLong(2L));
        slot.reserve(Instancio.create(UserId.class));

        slot.cancelReservation();

        assertThat(slot.isAvailable()).isTrue();
        assertThat(getField(slot, "reservation")).isNull();
    }

    @Test
    void isAvailableReflectsReservationStatus() {
        final Slot slot =
                Slot.newAvailable(LocalDateTime.now(), LocalDateTime.now().plusHours(1));

        assertThat(slot.isAvailable()).isTrue();
        slot.reserve(Instancio.create(UserId.class));
        assertThat(slot.isAvailable()).isFalse();
    }

    @Test
    void equalsComparesByIdentifierOnly() {
        final SlotId sharedId = SlotId.fromLong(3L);

        final Slot first = Instancio.of(Slot.class)
                .set(field(Slot.class, "id"), sharedId)
                .set(field(Slot.class, "reserved"), false)
                .ignore(field(Slot.class, "reservation"))
                .create();

        final Slot second = Instancio.of(Slot.class)
                .set(field(Slot.class, "id"), sharedId)
                .set(field(Slot.class, "reserved"), true)
                .ignore(field(Slot.class, "reservation"))
                .create();

        final Slot different = Instancio.of(Slot.class)
                .set(field(Slot.class, "id"), SlotId.fromLong(4L))
                .ignore(field(Slot.class, "reservation"))
                .create();

        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
        assertThat(first).isNotEqualTo(different);
    }
}
