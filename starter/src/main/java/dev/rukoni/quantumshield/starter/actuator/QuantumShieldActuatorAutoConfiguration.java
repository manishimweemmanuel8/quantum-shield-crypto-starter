package dev.rukoni.quantumshield.starter.actuator;

import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(HealthIndicator.class)
@ConditionalOnProperty(prefix = "quantum-shield", name = "actuator-enabled", havingValue = "true", matchIfMissing = true)
public class QuantumShieldActuatorAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "quantumShieldHealthIndicator")
    public HealthIndicator quantumShieldHealthIndicator(KeyManagerClient kms, StreamRegistry registry) {
        return new QuantumShieldHealthIndicator(kms, registry);
    }

    @Bean
    @ConditionalOnAvailableEndpoint(endpoint = QuantumShieldRotationsEndpoint.class)
    public QuantumShieldRotationsEndpoint quantumShieldRotationsEndpoint(StreamRegistry registry) {
        return new QuantumShieldRotationsEndpoint(registry);
    }
}
