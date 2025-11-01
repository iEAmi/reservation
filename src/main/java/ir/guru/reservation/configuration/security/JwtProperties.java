package ir.guru.reservation.configuration.security;

import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.Base64;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application.security.jwt")
public record JwtProperties(
        @NotBlank(message = "jwt.validation.secret.required")
        String secret,

        @NotBlank(message = "jwt.validation.expiration.required")
        String expiration) {

    public Duration expirationDuration() {
        return Duration.parse(expiration);
    }

    public byte[] secretBytes() {
        final var decoder = Base64.getDecoder();
        return decoder.decode(secret);
    }
}
