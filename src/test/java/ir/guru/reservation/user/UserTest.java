package ir.guru.reservation.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

import java.time.Duration;
import java.time.LocalDateTime;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

final class UserTest {

    @Test
    void createInitialisesTimestampsAndFields() {
        final LocalDateTime before = LocalDateTime.now().minus(Duration.ofSeconds(1));
        final Username username = Username.fromString("tester");
        final EmailAddress email = EmailAddress.fromString("tester@example.com");
        final Password password = Password.fromString("s3cr3t");

        final User result = User.create(username, email, password);

        assertThat(result.getId()).isNull();
        assertThat(result.getUsername()).isEqualTo(username);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getPassword()).isEqualTo(password);
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();
        assertThat(result.getCreatedAt()).isEqualTo(result.getUpdatedAt());
        assertThat(result.getCreatedAt()).isAfter(before);
    }

    @Test
    void equalsComparesByIdentifierOnly() {
        final UserId sharedId = Instancio.create(UserId.class);

        final User first = Instancio.of(User.class)
                .set(field(User.class, "id"), sharedId)
                .set(field(User.class, "username"), Username.fromString("first"))
                .set(field(User.class, "email"), EmailAddress.fromString("first@example.com"))
                .set(field(User.class, "password"), Password.fromString("password"))
                .set(field(User.class, "createdAt"), LocalDateTime.now())
                .set(field(User.class, "updatedAt"), LocalDateTime.now())
                .create();

        final User second = Instancio.of(User.class)
                .set(field(User.class, "id"), sharedId)
                .set(field(User.class, "username"), Username.fromString("second"))
                .set(field(User.class, "email"), EmailAddress.fromString("second@example.com"))
                .set(field(User.class, "password"), Password.fromString("password"))
                .set(field(User.class, "createdAt"), LocalDateTime.now())
                .set(field(User.class, "updatedAt"), LocalDateTime.now())
                .create();

        final User differentId = Instancio.of(User.class)
                .set(field(User.class, "id"), Instancio.create(UserId.class))
                .set(field(User.class, "username"), Username.fromString("different"))
                .set(field(User.class, "email"), EmailAddress.fromString("different@example.com"))
                .set(field(User.class, "password"), Password.fromString("password"))
                .set(field(User.class, "createdAt"), LocalDateTime.now())
                .set(field(User.class, "updatedAt"), LocalDateTime.now())
                .create();

        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
        assertThat(first).isNotEqualTo(differentId);
        assertThat(first).isNotEqualTo("not-a-user");
    }
}
