package ir.guru.reservation.user.converter;

import ir.guru.reservation.user.EmailAddress;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class EmailAddressStringConverter implements Converter<String, EmailAddress> {

    // TODO: write test
    @Override
    public EmailAddress convert(final String source) {
        return EmailAddress.fromString(source);
    }
}
