package dev.rukoni.quantumshield.adapter.vault;

import dev.rukoni.quantumshield.spi.StreamKeyHandle;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.vault.VaultContainer;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class VaultTransitKeyManagerClientIT {

    @Container
    static final VaultContainer<?> VAULT = new VaultContainer<>("hashicorp/vault:1.17")
            .withVaultToken("root")
            .withInitCommand(
                    "secrets enable transit",
                    "write -f transit/keys/quantum-shield");

    static VaultTemplate vault;

    @BeforeAll
    static void initVault() {
        URI uri = URI.create(VAULT.getHttpHostAddress());
        vault = new VaultTemplate(VaultEndpoint.from(uri), new TokenAuthentication("root"));
    }

    @Test
    void deriveReturnsPlaintextDek() {
        var kms = new VaultTransitKeyManagerClient(vault, "transit", "quantum-shield");
        StreamKeyHandle handle = kms.deriveStreamKey("s-1");
        assertThat(handle.key()).hasSize(32);
        kms.destroy("s-1");
    }

    @Test
    void rotateProducesDifferentKey() {
        var kms = new VaultTransitKeyManagerClient(vault, "transit", "quantum-shield");
        byte[] first = kms.deriveStreamKey("s-2").key().clone();
        byte[] rotated = kms.rotate("s-2").key();
        assertThat(rotated).isNotEqualTo(first);
        kms.destroy("s-2");
    }
}
