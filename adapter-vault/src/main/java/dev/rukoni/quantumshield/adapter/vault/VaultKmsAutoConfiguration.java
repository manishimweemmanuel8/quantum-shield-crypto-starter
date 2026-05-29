package dev.rukoni.quantumshield.adapter.vault;

import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.starter.QuantumShieldProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultTemplate;

import java.net.URI;

@AutoConfiguration
@ConditionalOnClass(VaultTemplate.class)
@ConditionalOnProperty(prefix = "quantum-shield.kms", name = "provider", havingValue = "vault")
public class VaultKmsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public VaultTemplate quantumShieldVaultTemplate(QuantumShieldProperties props) {
        QuantumShieldProperties.Kms.Vault v = props.getKms().getVault();
        if (v.getUri() == null || v.getToken() == null) {
            throw new IllegalStateException(
                    "quantum-shield.kms.vault.uri and .token are required when provider=vault");
        }
        return new VaultTemplate(VaultEndpoint.from(URI.create(v.getUri())),
                new TokenAuthentication(v.getToken()));
    }

    @Bean
    @ConditionalOnMissingBean
    public KeyManagerClient vaultKeyManagerClient(VaultTemplate vault, QuantumShieldProperties props) {
        QuantumShieldProperties.Kms.Vault v = props.getKms().getVault();
        return new VaultTransitKeyManagerClient(vault, v.getTransitMount(), v.getKeyName());
    }
}
