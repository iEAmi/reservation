package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Disabled
@Transactional
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers(disabledWithoutDocker = true)
class AtomicUpdateNearestAvailableSlotReserverIntegrationTest {
    private @Autowired Clock clock;
    private @Autowired EntityManager entityManager;
    private @Autowired SlotRepository slotRepository;
    private @Autowired AtomicUpdateNearestAvailableSlotReserver reserver;

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres");

    @DynamicPropertySource
    static void dbProps(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void cleanDatabase() {
        entityManager.createQuery("DELETE FROM Reservation").executeUpdate();
        entityManager.createQuery("DELETE FROM Slot").executeUpdate();
        entityManager.clear();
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
    }

    @Test
    void preventsDoubleBookingViaAtomicUpdate() throws Exception {
        final var slotStart = LocalDateTime.now(clock).plusHours(1);
        final var slot = slotRepository.save(Slot.newAvailable(slotStart, slotStart.plusHours(1)));
        entityManager.flush();
        entityManager.clear();

        final var startGate = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(2);

        final Callable<AttemptResult> firstAttempt = reservationAttempt(startGate, UserId.fromLong(200), slotStart);
        final Callable<AttemptResult> secondAttempt = reservationAttempt(startGate, UserId.fromLong(201), slotStart);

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
                .isEqualTo(successful.getFirst().userId());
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
}
