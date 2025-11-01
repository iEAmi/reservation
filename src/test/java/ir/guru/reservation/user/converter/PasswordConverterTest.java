package ir.guru.reservation.user.converter;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.Password;
import org.junit.jupiter.api.Test;

final class PasswordConverterTest {
    private final PasswordAttributeConverter attributeConverter = new PasswordAttributeConverter();
    private final PasswordStringConverter stringConverter = new PasswordStringConverter();

    @Test
    void attributeConverterRoundTripsNonNullValue() {
        final Password password = Password.fromString("secret");

        final String dbValue = attributeConverter.convertToDatabaseColumn(password);

        assertThat(dbValue).isEqualTo(password.toString());
        assertThat(attributeConverter.convertToEntityAttribute(dbValue)).isEqualTo(password);
    }

    @Test
    void attributeConverterHandlesNulls() {
        assertThat(attributeConverter.convertToDatabaseColumn(null)).isNull();
        assertThat(attributeConverter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void stringConverterDelegatesToFactory() {
        final String value = "p@ssw0rd";
        assertThat(stringConverter.convert(value)).isEqualTo(Password.fromString(value));
    }
}
