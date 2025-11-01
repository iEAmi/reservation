package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

final class EmailAddressTest {

    @Test
    void fromStringNormalisesCaseAndWhitespace() {
        final EmailAddress email = EmailAddress.fromString("  Person.Name@Example.COM  ");

        assertThat(email.toString()).isEqualTo("person.name@example.com");
    }

    @Test
    void fromStringRejectsBlankValues() {
        assertThatThrownBy(() -> EmailAddress.fromString("   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fromStringRejectsInvalidFormat() {
        assertThatThrownBy(() -> EmailAddress.fromString("invalid-email"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
