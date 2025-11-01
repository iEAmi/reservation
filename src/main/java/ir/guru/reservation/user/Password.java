package ir.guru.reservation.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Password {
    private final String value;

    // TODO: write test
    @JsonCreator
    public static Password fromString(final String rawValue) {
        if (rawValue.isBlank()) throw new IllegalArgumentException("Password is required");

        return new Password(rawValue);
    }

    // TODO: write test
    @JsonValue
    @Override
    public String toString() {
        return value;
    }
}
