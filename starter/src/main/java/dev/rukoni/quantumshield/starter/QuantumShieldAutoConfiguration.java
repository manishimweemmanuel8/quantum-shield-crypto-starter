package dev.rukoni.quantumshield.starter;

import dev.rukoni.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.jpa.EphemeralCryptoEngineHolder;
import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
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
