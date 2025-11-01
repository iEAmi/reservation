package ir.guru.reservation.slot;

import ir.guru.reservation.user.UserId;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

public interface UserAvailabilityValidator {
    void guardAgainstNotAvailableUser(final UserId userId) throws UserAvailableException;

    @Getter
    @RequiredArgsConstructor
    final class UserAvailableException extends Exception {
        private final UserId userId;
    }
}
