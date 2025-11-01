package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.EmailAddress;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.lang.Nullable;

@Converter(autoApply = true)
final class EmailAddressAttributeConverter implements AttributeConverter<EmailAddress, String> {

    // TODO: write test
    @Override
    public @Nullable String convertToDatabaseColumn(final @Nullable EmailAddress attribute) {
        return attribute != null ? attribute.toString() : null;
    }

    // TODO: write test
    @Override
    public @Nullable EmailAddress convertToEntityAttribute(final @Nullable String dbData) {
        return dbData != null ? EmailAddress.fromString(dbData) : null;
    }
}
