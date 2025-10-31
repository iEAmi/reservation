package ir.guru.reservation.slot;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "slots")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "slots_seq", sequenceName = "slots_seq", allocationSize = 1)
class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "slots_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "is_reserved", nullable = false)
    private boolean reserved;

    public static Slot create(final LocalDateTime startTime, final LocalDateTime endTime) {
        return new Slot(null, startTime, endTime, false);
    }

    public void markReserved() {
        reserved = true;
    }

    public void markAvailable() {
        reserved = false;
    }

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
