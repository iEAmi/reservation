package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.Username;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class UsernameStringConverter implements Converter<String, Username> {

    // TODO: write test
    @Override
    public Username convert(final String source) {
        return Username.fromString(source);
    }
}
