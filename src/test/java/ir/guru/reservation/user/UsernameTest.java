package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

final class UsernameTest {

    @Test
    void fromStringTrimsAndNormalises() {
        final String base = "test-user";
        final Username username = Username.fromString("  " + base + "  ");

        assertThat(username.toString()).isEqualTo(base.trim());
    }

    @Test
    void fromStringRejectsBlankValues() {
        assertThatThrownBy(() -> Username.fromString("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}
