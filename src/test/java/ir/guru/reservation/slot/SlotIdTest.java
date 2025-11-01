package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

final class SlotIdTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void fromLongCreatesValueObject() {
        final long value = 24L;

        final SlotId slotId = SlotId.fromLong(value);

        assertThat(slotId).hasToString(String.valueOf(value));
        assertThat(slotId).isEqualTo(SlotId.fromLong(value));
        assertThat(slotId).isNotEqualTo(SlotId.fromLong(value + 1));
    }

    @Test
    void jsonValueSerialisesToPrimitiveLong() throws JsonProcessingException {
        final long value = 48L;
        final SlotId slotId = SlotId.fromLong(value);

        final String serialised = OBJECT_MAPPER.writeValueAsString(slotId);

        assertThat(serialised).isEqualTo(String.valueOf(value));
    }
}
