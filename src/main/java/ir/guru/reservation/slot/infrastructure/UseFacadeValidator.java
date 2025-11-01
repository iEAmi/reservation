package ir.guru.reservation.slot.infrastructure;

import ir.guru.reservation.slot.UserAvailabilityValidator;
import ir.guru.reservation.user.UserFacade;
import ir.guru.reservation.user.UserId;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class UseFacadeValidator implements UserAvailabilityValidator {
    private final UserFacade userFacade;

    // TODO: write test
    @Override
    public void guardAgainstNotAvailableUser(final UserId userId) throws UserAvailableException {
        final var isUserAvailable = userFacade.availableById(userId);
        if (isUserAvailable) return;

        throw new UserAvailableException(userId);
    }
}
