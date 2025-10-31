package ir.guru.reservation.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
final class OpenApiConfiguration {
    private static final String SCHEME_NAME = "bearerAuth";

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
}
