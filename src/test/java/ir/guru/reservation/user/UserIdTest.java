package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

final class UserIdTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void fromLongCreatesValueObject() {
        final long value = 42L;

        final UserId userId = UserId.fromLong(value);

        assertThat(userId).hasToString(String.valueOf(value));
        assertThat(userId).isEqualTo(UserId.fromLong(value));
        assertThat(userId).isNotEqualTo(UserId.fromLong(value + 1));
    }

    @Test
    void jsonValueSerialisesToPrimitiveLong() throws JsonProcessingException {
        final long value = 84L;
        final UserId userId = UserId.fromLong(value);

        final String serialised = OBJECT_MAPPER.writeValueAsString(userId);

        assertThat(serialised).isEqualTo(String.valueOf(value));
    }
}
