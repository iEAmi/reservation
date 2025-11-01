package ir.guru.reservation.user.converter;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.UserId;
import org.junit.jupiter.api.Test;

final class UserIdLongConverterTest {
    private final UserIdLongConverter converter = new UserIdLongConverter();

    @Test
    void convertsPrimitiveLongToValueObject() {
        final long value = 123L;
        assertThat(converter.convert(value)).isEqualTo(UserId.fromLong(value));
    }
}
