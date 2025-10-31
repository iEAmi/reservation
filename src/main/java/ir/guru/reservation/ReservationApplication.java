package ir.guru.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.RollbackOn;

import java.time.Clock;

@EnableCaching
@EnableWebSecurity
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableConfigurationProperties
@EnableTransactionManagement(rollbackOn = RollbackOn.ALL_EXCEPTIONS)
public class ReservationApplication {

    public static void main(final String[] args) {
        SpringApplication.run(ReservationApplication.class, args);
    }

    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }
}
