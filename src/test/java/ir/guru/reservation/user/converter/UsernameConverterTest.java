package ir.guru.reservation.user.converter;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.Username;
import org.junit.jupiter.api.Test;

final class UsernameConverterTest {
    private final UsernameAttributeConverter attributeConverter = new UsernameAttributeConverter();
    private final UsernameStringConverter stringConverter = new UsernameStringConverter();

    @Test
    void attributeConverterRoundTripsNonNullValue() {
        final Username username = Username.fromString("username");

        final String dbValue = attributeConverter.convertToDatabaseColumn(username);

        assertThat(dbValue).isEqualTo(username.toString());
        assertThat(attributeConverter.convertToEntityAttribute(dbValue)).isEqualTo(username);
    }

    @Test
    void attributeConverterHandlesNulls() {
        assertThat(attributeConverter.convertToDatabaseColumn(null)).isNull();
        assertThat(attributeConverter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void stringConverterDelegatesToFactory() {
        final String value = "tester";
        assertThat(stringConverter.convert(value)).isEqualTo(Username.fromString(value));
    }
}
