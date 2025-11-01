package ir.guru.reservation.user.converter;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.EmailAddress;
import org.junit.jupiter.api.Test;

final class EmailAddressConverterTest {
    private final EmailAddressAttributeConverter attributeConverter = new EmailAddressAttributeConverter();
    private final EmailAddressStringConverter stringConverter = new EmailAddressStringConverter();

    @Test
    void attributeConverterRoundTripsNonNullValue() {
        final EmailAddress email = EmailAddress.fromString("user@example.com");

        final String dbValue = attributeConverter.convertToDatabaseColumn(email);

        assertThat(dbValue).isEqualTo(email.toString());
        assertThat(attributeConverter.convertToEntityAttribute(dbValue)).isEqualTo(email);
    }

    @Test
    void attributeConverterHandlesNulls() {
        assertThat(attributeConverter.convertToDatabaseColumn(null)).isNull();
        assertThat(attributeConverter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void stringConverterDelegatesToFactory() {
        final String value = "person@example.com";
        assertThat(stringConverter.convert(value)).isEqualTo(EmailAddress.fromString(value));
    }
}
