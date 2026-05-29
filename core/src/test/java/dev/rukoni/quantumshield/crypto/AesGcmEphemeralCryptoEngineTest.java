package dev.rukoni.quantumshield.crypto;

import dev.rukoni.quantumshield.adapter.inmemory.InMemoryKeyManagerClient;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.spi.EncryptedPayload;
import dev.rukoni.quantumshield.spi.EncryptionContext;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.Size;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AesGcmEphemeralCryptoEngineTest {

    private KeyManagerClient kms;
    private StreamRegistry registry;
    private AesGcmEphemeralCryptoEngine engine;

    @BeforeEach
    void setUp() {
        kms = new InMemoryKeyManagerClient();
        registry = new StreamRegistry(kms, 60_000);
        engine = new AesGcmEphemeralCryptoEngine(registry, kms);
    }

    @Test
    void roundTrip() {
        EncryptionContext ctx = new EncryptionContext("Customer", "nationalId");
        byte[] pt = "secret-id".getBytes(StandardCharsets.UTF_8);
        EncryptedPayload p = engine.encrypt(pt, ctx);
        assertThat(engine.decrypt(p, ctx)).isEqualTo(pt);
    }

    @Test
    void aadMismatchFails() {
        EncryptionContext a = new EncryptionContext("Customer", "nationalId");
        EncryptionContext b = new EncryptionContext("Customer", "email");
        EncryptedPayload p = engine.encrypt("x".getBytes(), a);
        assertThatThrownBy(() -> engine.decrypt(p, b))
                .isInstanceOf(CryptoFailureException.class);
    }

    @Test
    void tamperedCiphertextRejected() {
        EncryptionContext ctx = new EncryptionContext("Customer", "nationalId");
        EncryptedPayload p = engine.encrypt("hello".getBytes(), ctx);
        p.ciphertext()[0] ^= 0x01;
        assertThatThrownBy(() -> engine.decrypt(p, ctx))
                .isInstanceOf(CryptoFailureException.class);
    }

    @Property(tries = 50)
    void propertyRoundTrip(@ForAll @Size(min = 0, max = 4096) byte[] plaintext) {
        EncryptionContext ctx = new EncryptionContext("E", "f");
        EncryptedPayload p = engine.encrypt(plaintext, ctx);
        assertThat(engine.decrypt(p, ctx)).isEqualTo(plaintext);
    }
}
