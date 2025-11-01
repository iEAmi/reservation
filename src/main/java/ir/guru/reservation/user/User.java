package ir.guru.reservation.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "users")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "users_seq", sequenceName = "users_seq", allocationSize = 1)
class User {

    @EmbeddedId
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @Column(name = "id", nullable = false)
    private UserId id;

    @Column(name = "username", nullable = false, unique = true)
    private Username username;

    @Column(name = "email", nullable = false, unique = true)
    private EmailAddress email;

    @Column(name = "password", nullable = false)
    private Password password;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // TODO: write test
    static User create(final Username username, final EmailAddress email, final Password password) {
        final var now = LocalDateTime.now();
        return new User(null, username, email, password, now, now);
    }

    // TODO: write test
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof User user)) return false;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
