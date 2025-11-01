package ir.guru.reservation.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Username {
    private final String value;

    // TODO: write test
    @JsonCreator
    public static Username fromString(final String rawValue) {
        if (rawValue.isBlank()) throw new IllegalArgumentException("Username is required");
        final var normalized = rawValue.trim();

        return new Username(normalized);
    }

    // TODO: write test
    @JsonValue
    @Override
    public String toString() {
        return value;
    }
}
