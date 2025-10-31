package ir.guru.reservation.configuration;

import ir.guru.reservation.slot.AvailableSlot;
import ir.guru.reservation.slot.AvailableSlotRepository;
import ir.guru.reservation.user.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final AvailableSlotRepository availableSlotRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Override
    public void run(final String... args) {
        seedUsers();
        seedSlots();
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

    private void seedSlots() {
        if (availableSlotRepository.count() > 0) return;

        final var base = LocalDateTime.of(LocalDate.now(clock).plusDays(1), LocalTime.of(9, 0));
        final var slots = new ArrayList<AvailableSlot>();
        for (var day = 0; day < 5; day++) {
            final var dayStart = base.plusDays(day);
            for (var hour = 0; hour < 8; hour++) {
                final var start = dayStart.plusHours(hour);
                slots.add(AvailableSlot.create(start, start.plusHours(1)));
            }
        }

        availableSlotRepository.saveAll(slots);
    }
}
