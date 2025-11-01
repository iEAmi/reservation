package ir.guru.reservation.configuration.security;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class JpaUserDetailsService implements UserDetailsService {

    //    private final UserRepository userRepository;
    //    private final MessageSource messageSource;

    @Override
    public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
        return null;
        //        final var resolvedUsername = Username.fromString(username);
        //        final var user = userRepository
        //                .findByUsername(resolvedUsername)
        //                .orElseThrow(() -> new UsernameNotFoundException(messageSource.getMessage(
        //                        "auth.error.userNotFound", new Object[] {username},
        // LocaleContextHolder.getLocale())));
        //
        //        return org.springframework.security.core.userdetails.User.withUsername(
        //                        user.usernameValue().toString())
        //                .password(user.passwordValue().toString())
        //                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
        //                .build();
    }
}
