package ir.guru.reservation.configuration.security;

import java.time.Clock;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

//@Service
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TokenService {
    private final Clock clock;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;

    public String generateToken(final Authentication authentication) {
        final var now = clock.instant();
        final var expiry = now.plus(properties.expirationDuration());
        final var claims = JwtClaimsSet.builder()
                .issuer("reservation-service")
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(authentication.getName())
                .claim(
                        "roles",
                        authentication.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toSet()))
                .build();

        final var header = JwsHeader.with(MacAlgorithm.HS256).build();
        final var parameters = JwtEncoderParameters.from(header, claims);
        final var jwt = jwtEncoder.encode(parameters);
        return jwt.getTokenValue();
    }
}
