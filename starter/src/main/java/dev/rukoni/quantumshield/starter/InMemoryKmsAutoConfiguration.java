package dev.rukoni.quantumshield.starter;

import dev.rukoni.quantumshield.adapter.inmemory.InMemoryKeyManagerClient;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(before = QuantumShieldAutoConfiguration.class)
@ConditionalOnClass(InMemoryKeyManagerClient.class)
@ConditionalOnProperty(prefix = "quantum-shield.kms", name = "provider", havingValue = "inmemory", matchIfMissing = true)
public class InMemoryKmsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public KeyManagerClient inMemoryKeyManagerClient() {
        return new InMemoryKeyManagerClient();
    }
}
