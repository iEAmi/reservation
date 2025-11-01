package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.Username;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.lang.Nullable;

@Converter(autoApply = true)
final class UsernameAttributeConverter implements AttributeConverter<Username, String> {

    // TODO: write test
    @Override
    public @Nullable String convertToDatabaseColumn(final @Nullable Username attribute) {
        return attribute != null ? attribute.toString() : null;
    }

    @Override
    public @Nullable Username convertToEntityAttribute(final @Nullable String dbData) {
        return dbData != null ? Username.fromString(dbData) : null;
    }
}
