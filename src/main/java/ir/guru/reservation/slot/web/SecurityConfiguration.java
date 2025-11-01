package ir.guru.reservation.slot.web;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import ir.guru.reservation.configuration.security.JwtProperties;
import jakarta.servlet.http.HttpServletResponse;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration("slotSecurityConfiguration")
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfiguration {

//    @Bean
//    public SecurityFilterChain securityFilterChain(final HttpSecurity http, final JwtDecoder jwtDecoder)
//            throws Exception {
//        final var h2ConsoleMatcher = PathRequest.toH2Console();
//        final RequestMatcher authMatcher = request -> {
//            final var uri = request.getRequestURI();
//            return uri != null && uri.startsWith("/api/auth/");
//        };
//
//        http.csrf(csrf -> csrf.ignoringRequestMatchers(h2ConsoleMatcher, authMatcher))
//                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/login")
//                        .permitAll()
//                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/api/docs/**")
//                        .permitAll()
//                        .requestMatchers("/actuator/health")
//                        .permitAll()
//                        .requestMatchers(h2ConsoleMatcher)
//                        .permitAll()
//                        .requestMatchers(HttpMethod.GET, "/api/reservations/slots")
//                        .permitAll()
//                        .anyRequest()
//                        .authenticated())
//                .oauth2ResourceServer(resourceServer -> resourceServer
//                        .jwt(jwt -> jwt.decoder(jwtDecoder).jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                        .authenticationEntryPoint((request, response, authException) ->
//                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)))
//                .httpBasic(httpBasic -> httpBasic.disable())
//                .formLogin(form -> form.disable());
//
//        return http.build();
//    }
//
//    @Bean
//    public JwtDecoder jwtDecoder(final JwtProperties properties) {
//        final SecretKey secretKey = new SecretKeySpec(properties.secretBytes(), "HmacSHA256");
//        return NimbusJwtDecoder.withSecretKey(secretKey)
//                .macAlgorithm(MacAlgorithm.HS256)
//                .build();
//    }
//
//    @Bean
//    public JwtEncoder jwtEncoder(final JwtProperties properties) {
//        return new NimbusJwtEncoder(new ImmutableSecret<>(properties.secretBytes()));
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(final AuthenticationConfiguration configuration)
//            throws Exception {
//        return configuration.getAuthenticationManager();
//    }
//
//    @Bean
//    public JwtAuthenticationConverter jwtAuthenticationConverter() {
//        final var authoritiesConverter = new JwtGrantedAuthoritiesConverter();
//        authoritiesConverter.setAuthoritiesClaimName("roles");
//        authoritiesConverter.setAuthorityPrefix("");
//
//        final var converter = new JwtAuthenticationConverter();
//        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
//        return converter;
//    }
}
