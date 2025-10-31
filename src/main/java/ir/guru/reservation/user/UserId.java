package ir.guru.reservation.user;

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
public final class UserId implements Serializable {
    private long id;

    static UserId fromLong(long id) {
        return new UserId(id);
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
