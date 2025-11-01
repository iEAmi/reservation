package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.UserFacade;
import ir.guru.reservation.user.UserId;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(
        classes = AtomicUpdateNearestAvailableSlotReserverIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = {
    "application.reserve.concurrency-control=atomicUpdate",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@Import(AtomicUpdateNearestAvailableSlotReserverIntegrationTest.TestOverrides.class)
class AtomicUpdateNearestAvailableSlotReserverIntegrationTest {

    @Autowired
    private NearestAvailableSlotReserver reserver;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private Clock clock;

    @Autowired
    private TestOverrides.CapturingUserAvailabilityValidator userAvailabilityValidator;

    @BeforeEach
    void cleanDatabase() {
        entityManager.createQuery("DELETE FROM Reservation").executeUpdate();
        entityManager.createQuery("DELETE FROM Slot").executeUpdate();
        entityManager.clear();
        userAvailabilityValidator.clear();
    }

    @AfterEach
    void shutdownEntityManager() {
        entityManager.clear();
    }

    @Test
    void reservesNearestAvailableSlot() throws Exception {
        final var firstStart = LocalDateTime.now(clock).plusHours(1);
        final var secondStart = firstStart.plusHours(1);

        final var firstSlot = Slot.newAvailable(firstStart, firstStart.plusHours(1));
        final var secondSlot = Slot.newAvailable(secondStart, secondStart.plusHours(1));
        slotRepository.save(firstSlot);
        slotRepository.save(secondSlot);
        entityManager.flush();
        entityManager.clear();

        final var userId = UserId.fromLong(100);

        final var reservedSlotId = reserver.reserveNearestAvailableSlot(userId, null);

        entityManager.flush();
        entityManager.clear();

        final var reservedSlot = slotRepository.findById(reservedSlotId).orElseThrow();
        assertThat(reservedSlot.getStartTime()).isEqualTo(firstStart);
        assertThat(reservedSlot.isAvailable()).isFalse();
        assertThat(reservedSlot.getReservation()).isNotNull();
        assertThat(reservedSlot.getReservation().getUserId()).isEqualTo(userId);
        assertThat(userAvailabilityValidator.invokedUsers()).contains(userId);
    }

    @Test
    void preventsDoubleBookingViaAtomicUpdate() throws Exception {
        final var slotStart = LocalDateTime.now(clock).plusHours(1);
        final var slot = slotRepository.save(Slot.newAvailable(slotStart, slotStart.plusHours(1)));
        entityManager.flush();
        entityManager.clear();

        final var startGate = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(2);

        final Callable<AttemptResult> firstAttempt =
                reservationAttempt(startGate, UserId.fromLong(200), slotStart);
        final Callable<AttemptResult> secondAttempt =
                reservationAttempt(startGate, UserId.fromLong(201), slotStart);

        final Future<AttemptResult> firstFuture = executor.submit(firstAttempt);
        final Future<AttemptResult> secondFuture = executor.submit(secondAttempt);

        startGate.countDown();

        final var firstResult = firstFuture.get();
        final var secondResult = secondFuture.get();

        executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        final var results = List.of(firstResult, secondResult);
        final var successful = results.stream().filter(AttemptResult::isSuccess).toList();
        final var failed = results.stream().filter(AttemptResult::isFailure).toList();

        assertThat(successful).hasSize(1);
        assertThat(successful.get(0).slotId()).isEqualTo(slot.getId());
        assertThat(failed).hasSize(1);
        assertThat(failed.get(0).exception()).isInstanceOf(NoAvailableSlotException.class);

        entityManager.clear();
        final var persistedSlot = slotRepository.findById(slot.getId()).orElseThrow();
        assertThat(persistedSlot.isAvailable()).isFalse();
        assertThat(persistedSlot.getReservation()).isNotNull();
        assertThat(persistedSlot.getReservation().getUserId())
                .isEqualTo(successful.get(0).userId());

        assertThat(userAvailabilityValidator.invokedUsers())
                .contains(firstResult.userId(), secondResult.userId());
    }

    private Callable<AttemptResult> reservationAttempt(
            final CountDownLatch startGate, final UserId userId, final LocalDateTime preferredStart) {
        return () -> {
            startGate.await();
            try {
                final var slotId = reserver.reserveNearestAvailableSlot(userId, preferredStart);
                return AttemptResult.success(userId, slotId);
            } catch (Exception ex) {
                return AttemptResult.failure(userId, ex);
            }
        };
    }

    private record AttemptResult(UserId userId, SlotId slotId, Exception exception) {

        private static AttemptResult success(final UserId userId, final SlotId slotId) {
            return new AttemptResult(Objects.requireNonNull(userId), Objects.requireNonNull(slotId), null);
        }

        private static AttemptResult failure(final UserId userId, final Exception exception) {
            return new AttemptResult(Objects.requireNonNull(userId), null, Objects.requireNonNull(exception));
        }

        private boolean isSuccess() {
            return slotId != null;
        }

        private boolean isFailure() {
            return exception != null;
        }
    }

    @TestConfiguration
    static class TestOverrides {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2024-12-29T09:00:00Z"), ZoneOffset.UTC);
        }

        @Bean
        @Primary
        CapturingUserAvailabilityValidator userAvailabilityValidator() {
            return new CapturingUserAvailabilityValidator();
        }

        static final class CapturingUserAvailabilityValidator implements UserAvailabilityValidator {
            private final java.util.concurrent.CopyOnWriteArrayList<UserId> invokedUsers =
                    new java.util.concurrent.CopyOnWriteArrayList<>();

            @Override
            public void guardAgainstNotAvailableUser(final UserId userId) {
                invokedUsers.add(userId);
            }

            List<UserId> invokedUsers() {
                return List.copyOf(invokedUsers);
            }

            void clear() {
                invokedUsers.clear();
            }
        }
    }

    @SpringBootApplication(scanBasePackages = "ir.guru")
    static class TestApplication {}
}
