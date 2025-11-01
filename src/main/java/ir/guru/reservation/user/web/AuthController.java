package ir.guru.reservation.user.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.configuration.security.JwtProperties;
import ir.guru.reservation.configuration.security.TokenService;
import ir.guru.reservation.exception.HttpResponseRuntimeException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController
//@Tag(name = "Authentication")
//@RequestMapping("/api/auth")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class AuthController {
    private final TokenService tokenService;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    private TokenResponse login(@Valid @RequestBody final LoginRequest request) {
        try {
            final var authentication = authenticate(request);
            final var token = tokenService.generateToken(authentication);
            return TokenResponse.of(token, jwtProperties.expirationDuration());
        } catch (final AuthenticationException ex) {
            throw HttpResponseRuntimeException.badRequest("auth.error.invalidCredentials");
        }
    }

    private Authentication authenticate(final LoginRequest request) {
        final var credentials = new UsernamePasswordAuthenticationToken(request.username(), request.password());
        return authenticationManager.authenticate(credentials);
    }

    private record LoginRequest(
            @JsonProperty("username") @NotBlank(message = "auth.validation.username.required")
            String username,

            @JsonProperty("password") @NotBlank(message = "auth.validation.password.required")
            String password) {}

    private record TokenResponse(
            @JsonProperty("accessToken") String accessToken,
            @JsonProperty("tokenType") String tokenType,
            @JsonProperty("expiresInSeconds") long expiresInSeconds) {

        private static TokenResponse of(final String token, final Duration expiresIn) {
            return new TokenResponse(token, "Bearer", expiresIn.toSeconds());
        }
    }
}
