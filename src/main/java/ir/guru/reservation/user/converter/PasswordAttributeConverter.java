package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.Password;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.lang.Nullable;

@Converter(autoApply = true)
final class PasswordAttributeConverter implements AttributeConverter<Password, String> {

    // TODO: write test
    @Override
    public @Nullable String convertToDatabaseColumn(final @Nullable Password attribute) {
        return attribute != null ? attribute.toString() : null;
    }

    // TODO: write test
    @Override
    public @Nullable Password convertToEntityAttribute(final @Nullable String dbData) {
        return dbData != null ? Password.fromString(dbData) : null;
    }
}
