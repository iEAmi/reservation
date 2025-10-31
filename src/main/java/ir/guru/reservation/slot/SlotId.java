package ir.guru.reservation.slot;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@Embeddable
@EqualsAndHashCode
@FieldNameConstants
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public final class SlotId implements Serializable {
    private long id;

    static SlotId fromLong(long id) {
        return new SlotId(id);
    }

    @JsonValue
    private Long toLong() {
        return id;
    }

    @Override
    public String toString() {
        return String.valueOf(id);
    }
}
