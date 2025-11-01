package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.Password;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class PasswordStringConverter implements Converter<String, Password> {

    // TODO: write test
    @Override
    public Password convert(final String source) {
        return Password.fromString(source);
    }
}
