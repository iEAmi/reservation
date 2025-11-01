package ir.guru.reservation.user;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class UserNotFoundException extends Exception {
    private final UserId userId;
}
