package ir.guru.reservation.user;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

//@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class UserDataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(final String... args) {
        seedUsers();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        final var users = List.of(
                User.create(
                        Username.fromString("user1"),
                        EmailAddress.fromString("user1@example.com"),
                        Password.fromString(passwordEncoder.encode("password123"))),
                User.create(
                        Username.fromString("user2"),
                        EmailAddress.fromString("user2@example.com"),
                        Password.fromString(passwordEncoder.encode("password123"))),
                User.create(
                        Username.fromString("user3"),
                        EmailAddress.fromString("user3@example.com"),
                        Password.fromString(passwordEncoder.encode("password123"))));

        userRepository.saveAll(users);
    }
}
