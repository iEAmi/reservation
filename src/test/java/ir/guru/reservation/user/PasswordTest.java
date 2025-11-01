package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

final class PasswordTest {

    @Test
    void fromStringCreatesValueObject() {
        final String value = "p@ssw0rd";

        final Password password = Password.fromString(value);

        assertThat(password.toString()).isEqualTo(value);
    }

    @Test
    void fromStringRejectsBlankPasswords() {
        assertThatThrownBy(() -> Password.fromString("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}
