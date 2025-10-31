package ir.guru.reservation.slot;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "available_slots")
@Getter(AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(name = "available_slots_seq", sequenceName = "available_slots_seq", allocationSize = 1)
class AvailableSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "available_slots_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "is_reserved", nullable = false)
    private boolean reserved;

    public static AvailableSlot create(final LocalDateTime startTime, final LocalDateTime endTime) {
        return new AvailableSlot(null, startTime, endTime, false);
    }

    public void markReserved() {
        reserved = true;
    }

    public void markAvailable() {
        reserved = false;
    }
}
