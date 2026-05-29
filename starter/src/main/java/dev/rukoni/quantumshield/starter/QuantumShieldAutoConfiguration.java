package dev.emma.quantumshield.starter;

import dev.emma.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.emma.quantumshield.internal.StreamRegistry;
import dev.emma.quantumshield.jpa.EphemeralCryptoEngineHolder;
import dev.emma.quantumshield.spi.EphemeralCryptoEngine;
import dev.emma.quantumshield.spi.KeyManagerClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(QuantumShieldProperties.class)
public class QuantumShieldAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public StreamRegistry streamRegistry(KeyManagerClient kms, QuantumShieldProperties props) {
        return new StreamRegistry(kms, props.getCache().getTtl().toMillis());
    }

    @Bean
    @ConditionalOnMissingBean
    public EphemeralCryptoEngine ephemeralCryptoEngine(StreamRegistry registry, KeyManagerClient kms) {
        EphemeralCryptoEngine engine = new AesGcmEphemeralCryptoEngine(registry, kms);
        EphemeralCryptoEngineHolder.set(engine);
        return engine;
    }
}
