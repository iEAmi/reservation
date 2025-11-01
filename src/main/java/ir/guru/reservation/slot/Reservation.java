package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "reservations")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "reservations_seq", sequenceName = "reservations_seq", allocationSize = 1)
class Reservation {

    @EmbeddedId
    @AttributeOverride(name = SlotId.Fields.id, column = @Column(name = "slot_id", nullable = false))
    private SlotId slotId;

    /**
     * {@link Slot} is only here because of hibernate. Never use this directly.
     */
    @Setter(AccessLevel.PACKAGE)
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private Slot slot;

    @AttributeOverride(name = UserId.Fields.id, column = @Column(name = "user_id", nullable = false))
    private UserId userId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // TODO: write test
    static Reservation reservedNow(final Slot slot, final UserId userId) {
        final var now = LocalDateTime.now();
        return new Reservation(slot.getId(), slot, userId, now);
    }
}
