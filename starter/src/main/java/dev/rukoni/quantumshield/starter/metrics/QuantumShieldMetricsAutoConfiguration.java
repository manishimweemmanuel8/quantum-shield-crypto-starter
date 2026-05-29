package dev.rukoni.quantumshield.starter.metrics;

import dev.rukoni.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.jpa.EphemeralCryptoEngineHolder;
import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.starter.QuantumShieldAutoConfiguration;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@AutoConfiguration(before = QuantumShieldAutoConfiguration.class)
@ConditionalOnClass(MeterRegistry.class)
@ConditionalOnProperty(prefix = "quantum-shield", name = "metrics-enabled", havingValue = "true", matchIfMissing = true)
public class QuantumShieldMetricsAutoConfiguration {

    @Bean
    @Primary
    public EphemeralCryptoEngine meteredEphemeralCryptoEngine(
            StreamRegistry registry, KeyManagerClient kms, MeterRegistry meters) {
        EphemeralCryptoEngine delegate = new AesGcmEphemeralCryptoEngine(registry, kms);
        EphemeralCryptoEngine metered = new MeteredEphemeralCryptoEngine(delegate, meters);
        EphemeralCryptoEngineHolder.set(metered);
        return metered;
    }

}
