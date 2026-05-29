package dev.emma.quantumshield.starter.metrics;

import dev.emma.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.emma.quantumshield.internal.StreamRegistry;
import dev.emma.quantumshield.jpa.EphemeralCryptoEngineHolder;
import dev.emma.quantumshield.spi.EphemeralCryptoEngine;
import dev.emma.quantumshield.spi.KeyManagerClient;
import dev.emma.quantumshield.starter.QuantumShieldAutoConfiguration;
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
