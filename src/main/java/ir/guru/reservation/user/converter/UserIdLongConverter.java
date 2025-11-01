package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.UserId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class UserIdLongConverter implements Converter<Long, UserId> {

    // TODO: write test
    @Override
    public UserId convert(Long source) {
        return UserId.fromLong(source);
    }
}
