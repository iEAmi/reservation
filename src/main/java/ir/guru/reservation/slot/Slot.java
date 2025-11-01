package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

@Entity
@Table(name = "slots")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "slots_seq", sequenceName = "slots_seq", allocationSize = 1)
@NamedEntityGraphs({
    @NamedEntityGraph(name = Slot.Graphs.WITH__RESERVATION, attributeNodes = @NamedAttributeNode("reservation"))
})
class Slot {

    static final class Graphs {
        static final String WITH__RESERVATION = "slot.reservation";
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "slots_seq")
    @Column(name = "id", nullable = false)
    private SlotId id;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @OneToOne(fetch = FetchType.EAGER, mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @PrimaryKeyJoinColumn
    private @Nullable Reservation reservation;

    @Column(name = "is_reserved", nullable = false)
    private boolean reserved;

    public static Slot newAvailable(final LocalDateTime startTime, final LocalDateTime endTime) {
        return new Slot(null, startTime, endTime, null, false);
    }

    // TODO: write test
    void reserve(final UserId userId) {
        this.reservation = Reservation.reservedNow(this, userId);
        this.reserved = true;
    }

    // TODO: write test
    void cancelReservation() {
        this.reservation = null;
        this.reserved = false;
    }

    // TODO: write test
    boolean isAvailable() {
        return !this.reserved;
    }

    // TODO: write test
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Slot slot)) return false;
        return Objects.equals(id, slot.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
