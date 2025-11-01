package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

final class UserXeroxTest {

    @Test
    void fromUserCopiesKeyFields() {
        final User user = Instancio.of(User.class)
                .set(field(User.class, "id"), Instancio.create(UserId.class))
                .set(field(User.class, "username"), Username.fromString("snapshot"))
                .set(field(User.class, "email"), EmailAddress.fromString("snapshot@example.com"))
                .create();

        final UserXerox xerox = UserXerox.fromUser(user);

        assertThat(xerox.id()).isEqualTo(user.getId());
        assertThat(xerox.username()).isEqualTo(user.getUsername());
        assertThat(xerox.email()).isEqualTo(user.getEmail());
    }
}
