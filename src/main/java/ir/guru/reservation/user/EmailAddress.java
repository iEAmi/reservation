package ir.guru.reservation.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmailAddress {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String value;

    // TODO: write test
    @JsonCreator
    public static EmailAddress fromString(final String rawValue) {
        if (rawValue.isBlank()) throw new IllegalArgumentException("Email address is required");
        final var normalized = rawValue.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(normalized).matches())
            throw new IllegalArgumentException("Email address format is invalid");

        return new EmailAddress(normalized);
    }

    // TODO: write test
    @JsonValue
    @Override
    public String toString() {
        return value;
    }
}
