package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import ir.guru.reservation.user.UserId;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

final class ReservationTest {

    @Test
    void reservedNowCreatesReservationSnapshot() {
        final Slot slot =
                Slot.newAvailable(LocalDateTime.now(), LocalDateTime.now().plusHours(1));
        final SlotId slotId = SlotId.fromLong(555L);
        setField(slot, "id", slotId);
        final UserId userId = UserId.fromLong(777L);

        final LocalDateTime before = LocalDateTime.now().minus(Duration.ofSeconds(1));

        final Reservation reservation = Reservation.reservedNow(slot, userId);

        assertThat(reservation.getSlotId()).isEqualTo(slotId);
        assertThat(reservation.getSlot()).isEqualTo(slot);
        assertThat(reservation.getUserId()).isEqualTo(userId);
        assertThat(reservation.getCreatedAt()).isAfter(before);
    }
}
