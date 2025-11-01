package ir.guru.reservation.user;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
class FindUserOperations {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    User requiredById(final UserId userId) throws UserNotFoundException {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Transactional(readOnly = true)
    boolean available(final UserId userId) {
        return userRepository.existsById(userId);
    }
}
