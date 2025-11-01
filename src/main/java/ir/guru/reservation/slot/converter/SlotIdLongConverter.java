package ir.guru.reservation.slot.converter;

import ir.guru.reservation.slot.SlotId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class SlotIdLongConverter implements Converter<Long, SlotId> {

    @Override
    public SlotId convert(Long source) {
        return SlotId.fromLong(source);
    }
}
