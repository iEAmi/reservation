package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

final class SlotXeroxTest {

    @Test
    void ofCopiesEssentialState() {
        final LocalDateTime start = LocalDateTime.now();
        final LocalDateTime end = start.plusHours(1);
        final Slot slot = Slot.newAvailable(start, end);
        final SlotId slotId = SlotId.fromLong(99L);
        setField(slot, "id", slotId);

        final SlotXerox xerox = SlotXerox.of(slot);

        assertThat(xerox.id()).isEqualTo(slotId);
        assertThat(xerox.startTime()).isEqualTo(start);
        assertThat(xerox.endTime()).isEqualTo(end);
        assertThat(xerox.reserved()).isFalse();
    }
}
