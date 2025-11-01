package ir.guru.reservation.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
final class OpenApiConfiguration {

    @Bean
    public OpenAPI openAPI() {
        final var info =
                new Info().title("Reservation API").version("v1").description("Reservation system API documentation");
        return new OpenAPI().info(info);
    }
}
