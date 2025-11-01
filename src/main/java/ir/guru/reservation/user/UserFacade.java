package ir.guru.reservation.user;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserFacade {
    private final FindUserOperations findUserOperations;

    public UserXerox requiredById(final UserId userId) throws UserNotFoundException {
        final var user = findUserOperations.requiredById(userId);
        return UserXerox.fromUser(user);
    }

    public boolean availableById(final UserId userId) {
        return findUserOperations.available(userId);
    }
}
