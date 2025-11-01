package ir.guru.reservation.slot.converter;

import ir.guru.reservation.slot.SlotId;
import ir.guru.reservation.user.EmailAddress;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.lang.Nullable;

@Converter(autoApply = true)
final class SlotIdAttributeConverter implements AttributeConverter<SlotId, Long> {

    @Override
    public @Nullable Long convertToDatabaseColumn(final @Nullable SlotId attribute) {
        return attribute != null ? attribute.toLong() : null;
    }

    @Override
    public @Nullable SlotId convertToEntityAttribute(final @Nullable Long dbData) {
        return dbData != null ? SlotId.fromLong(dbData) : null;
    }
}
