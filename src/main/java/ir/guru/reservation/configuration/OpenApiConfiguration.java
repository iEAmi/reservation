package ir.guru.reservation.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
final class OpenApiConfiguration {
    private static final String SCHEME_NAME = "bearerAuth";
    private static final String[] SWAGGER_PUBLIC_PATHS = {
        "/swagger-ui.html",
        "/swagger-ui/**",
        "/v3/api-docs",
        "/v3/api-docs/**",
        "/v3/api-docs.yaml",
        "/api/docs",
        "/api/docs/**",
        "/swagger-resources",
        "/swagger-resources/**"
    };

    @Bean
    public OpenAPI openAPI() {
        final var info =
                new Info().title("Reservation API").version("v1").description("Reservation system API documentation");

        final var securityScheme = new SecurityScheme()
                .name(SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");
        final var components = new Components().addSecuritySchemes(SCHEME_NAME, securityScheme);
        final var requirement = new SecurityRequirement().addList(SCHEME_NAME);
        return new OpenAPI().info(info).addSecurityItem(requirement).components(components);
    }

    @Bean
    SecurityFilterChain swaggerSecurity(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(registry -> registry.requestMatchers(
                                "/swagger-ui.html", "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui/**")
                        .permitAll()
                        .anyRequest()
                        .denyAll())
                .build();
    }
}
