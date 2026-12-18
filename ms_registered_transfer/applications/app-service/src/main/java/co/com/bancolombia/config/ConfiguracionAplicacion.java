package co.com.bancolombia.config;

import co.com.bancolombia.usecase.registroTransferencia.utils.GmfCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ConfiguracionAplicacion {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    GmfCalculator gmfCalculator() {
        return new GmfCalculator();
    }
}