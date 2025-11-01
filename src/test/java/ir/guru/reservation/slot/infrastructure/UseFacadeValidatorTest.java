package ir.guru.reservation.slot.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.instancio.Select.field;

import ir.guru.reservation.slot.UserAvailabilityValidator.UserAvailableException;
import ir.guru.reservation.user.UserFacade;
import ir.guru.reservation.user.UserId;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

final class UseFacadeValidatorTest {

    @Test
    void allowsAvailableUsers() throws UserAvailableException {
        final UserFacade userFacade = mock(UserFacade.class);
        final UseFacadeValidator validator = new UseFacadeValidator(userFacade);

        final UserId userId = Instancio.create(UserId.class);
        when(userFacade.availableById(userId)).thenReturn(true);

        validator.guardAgainstNotAvailableUser(userId);

        verify(userFacade).availableById(userId);
    }

    @Test
    void throwsWhenUserNotAvailable() {
        final UserFacade userFacade = mock(UserFacade.class);
        final UseFacadeValidator validator = new UseFacadeValidator(userFacade);

        final UserId userId = Instancio.create(UserId.class);
        when(userFacade.availableById(userId)).thenReturn(false);

        assertThatThrownBy(() -> validator.guardAgainstNotAvailableUser(userId))
                .isInstanceOf(UserAvailableException.class);
    }
}
