package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import ir.guru.reservation.user.UserId;
import java.time.LocalDateTime;
import java.util.Set;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

final class AvailableSlotsXeroxTest {

    @Test
    void fromEntitiesMapsSlotsToSnapshots() {
        final LocalDateTime base = LocalDateTime.now();
        final Slot available = Slot.newAvailable(base, base.plusHours(1));
        setField(available, "id", SlotId.fromLong(10L));

        final Slot reserved = Slot.newAvailable(base.plusDays(1), base.plusDays(1).plusHours(1));
        setField(reserved, "id", SlotId.fromLong(11L));
        reserved.reserve(Instancio.create(UserId.class));

        final AvailableSlotsXerox xerox = AvailableSlotsXerox.fromEntities(Set.of(available, reserved));

        assertThat(xerox.slots())
                .containsExactlyInAnyOrder(SlotXerox.of(available), SlotXerox.of(reserved));
    }
}
