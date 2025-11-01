package ir.guru.reservation.slot.converter;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.slot.SlotId;
import org.junit.jupiter.api.Test;

final class SlotIdLongConverterTest {
    private final SlotIdLongConverter converter = new SlotIdLongConverter();

    @Test
    void convertsPrimitiveLongToValueObject() {
        final long value = 321L;
        assertThat(converter.convert(value)).isEqualTo(SlotId.fromLong(value));
    }
}
