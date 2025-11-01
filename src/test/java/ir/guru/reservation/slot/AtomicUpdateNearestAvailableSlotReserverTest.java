package ir.guru.reservation.slot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AtomicUpdateNearestAvailableSlotReserverTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2024-12-29T09:00:00Z"), ZoneOffset.UTC);
    private static final UserId USER_ID = UserId.fromLong(42L);

    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<Slot> selectQuery;

    @Mock
    private Query updateQuery;

    @Mock
    private SlotRepository slotRepository;

    @Mock
    private UserAvailabilityValidator userAvailabilityValidator;

    private NearestAvailableSlotReserver.AtomicUpdateNearestAvailableSlotReserver reserver;

    @BeforeEach
    void setUp() {
        reserver = new NearestAvailableSlotReserver.AtomicUpdateNearestAvailableSlotReserver(
                CLOCK, entityManager, slotRepository, userAvailabilityValidator);
    }

    @Test
    void reservesNearestSlotWhenUpdateSucceeds() throws Exception {
        final var slot = newSlotAt(LocalDateTime.now(CLOCK));
        final var slotId = slot.getId();

        given(entityManager.createQuery(anyString(), eq(Slot.class))).willReturn(selectQuery);
        given(selectQuery.setParameter(eq("startTime"), any(LocalDateTime.class))).willReturn(selectQuery);
        given(selectQuery.setMaxResults(anyInt())).willReturn(selectQuery);
        given(selectQuery.getResultList()).willReturn(List.of(slot));

        given(entityManager.createQuery(anyString())).willReturn(updateQuery);
        given(updateQuery.setParameter(eq("slotId"), eq(slotId))).willReturn(updateQuery);
        given(updateQuery.executeUpdate()).willReturn(1);
        given(slotRepository.save(slot)).willReturn(slot);

        final var reservedSlotId = reserver.reserveNearestAvailableSlot(USER_ID, null);

        assertThat(reservedSlotId).isEqualTo(slotId);
        assertThat(slot.isAvailable()).isFalse();
        verify(slotRepository).save(slot);
        verify(userAvailabilityValidator).guardAgainstNotAvailableUser(USER_ID);

        final var startCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(selectQuery).setParameter(eq("startTime"), startCaptor.capture());
        assertThat(startCaptor.getValue()).isEqualTo(LocalDateTime.now(CLOCK));
    }

    @Test
    void throwsWhenNoSlotMatchesSearch() throws Exception {
        final var preferredStart = LocalDateTime.now(CLOCK).plusHours(1);

        given(entityManager.createQuery(anyString(), eq(Slot.class))).willReturn(selectQuery);
        given(selectQuery.setParameter(eq("startTime"), any(LocalDateTime.class))).willReturn(selectQuery);
        given(selectQuery.setMaxResults(anyInt())).willReturn(selectQuery);
        given(selectQuery.getResultList()).willReturn(List.of());

        assertThatThrownBy(() -> reserver.reserveNearestAvailableSlot(USER_ID, preferredStart))
                .isInstanceOf(NoAvailableSlotException.class)
                .hasFieldOrPropertyWithValue("earliestStart", preferredStart);

        verify(updateQuery, never()).executeUpdate();
        verify(slotRepository, never()).save(any());
    }

    @Test
    void throwsWhenAtomicUpdateFindsSlotAlreadyReserved() throws Exception {
        final var slot = newSlotAt(LocalDateTime.now(CLOCK).plusMinutes(30));
        final var slotId = slot.getId();
        final var preferredStart = LocalDateTime.now(CLOCK).plusMinutes(30);

        given(entityManager.createQuery(anyString(), eq(Slot.class))).willReturn(selectQuery);
        given(selectQuery.setParameter(eq("startTime"), any(LocalDateTime.class))).willReturn(selectQuery);
        given(selectQuery.setMaxResults(anyInt())).willReturn(selectQuery);
        given(selectQuery.getResultList()).willReturn(List.of(slot));

        given(entityManager.createQuery(anyString())).willReturn(updateQuery);
        given(updateQuery.setParameter(eq("slotId"), eq(slotId))).willReturn(updateQuery);
        given(updateQuery.executeUpdate()).willReturn(0);

        assertThatThrownBy(() -> reserver.reserveNearestAvailableSlot(USER_ID, preferredStart))
                .isInstanceOf(NoAvailableSlotException.class)
                .hasFieldOrPropertyWithValue("earliestStart", preferredStart);

        assertThat(slot.isAvailable()).isTrue();
        verify(slotRepository, never()).save(any());
    }

    private static Slot newSlotAt(final LocalDateTime startTime) {
        final var slot = Slot.newAvailable(startTime, startTime.plusHours(1));
        ReflectionTestUtils.setField(slot, "id", SlotId.fromLong(startTime.getHour()));
        return slot;
    }
}
