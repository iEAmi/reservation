package ir.guru.reservation.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "users_seq", sequenceName = "users_seq", allocationSize = 1)
class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 255)
    private Username username;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private EmailAddress email;

    @Column(name = "password", nullable = false, length = 255)
    private Password password;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public static User create(final Username username, final EmailAddress email, final Password password) {
        return new User(null, username, email, password, null, null);
    }

    public void changePassword(final Password newPassword) {
        password = newPassword;
    }
}
