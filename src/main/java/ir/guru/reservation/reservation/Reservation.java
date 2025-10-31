package ir.guru.reservation.reservation;

import ir.guru.reservation.slot.SlotId;
import ir.guru.reservation.user.UserId;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.lang.Nullable;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "reservations_seq", sequenceName = "reservations_seq", allocationSize = 1)
class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reservations_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @AttributeOverride(name = UserId.Fields.id, column = @Column(name = "user_id", nullable = false))
    private UserId userId;

    @AttributeOverride(name = SlotId.Fields.id, column = @Column(name = "slot_id", nullable = false))
    private SlotId slotId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "cancelled_at")
    private @Nullable LocalDateTime cancelledAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ReservationStatus status;

    static Reservation newActive(final UserId userId, final SlotId slotId) {
        final var now = LocalDateTime.now();
        return new Reservation(null, userId, slotId, now, null, ReservationStatus.ACTIVE);
    }

    public void cancel() {
        cancelledAt = LocalDateTime.now();
        status = ReservationStatus.CANCELLED;
    }
}
