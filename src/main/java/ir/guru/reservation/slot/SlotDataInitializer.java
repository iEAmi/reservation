package ir.guru.reservation.slot;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class SlotDataInitializer implements CommandLineRunner {
    private final Clock clock;
    private final SlotRepository slotRepository;

    @Override
    public void run(final String... args) {
        seedSlots();
    }

    private void seedSlots() {
        if (slotRepository.count() > 0) return;

        final var base = LocalDateTime.of(LocalDate.now(clock).plusDays(1), LocalTime.of(9, 0));
        final var slots = new ArrayList<Slot>();
        for (var day = 0; day < 5; day++) {
            final var dayStart = base.plusDays(day);
            for (var hour = 0; hour < 8; hour++) {
                final var start = dayStart.plusHours(hour);
                slots.add(Slot.newAvailable(start, start.plusHours(1)));
            }
        }

        slotRepository.saveAll(slots);
    }
}
