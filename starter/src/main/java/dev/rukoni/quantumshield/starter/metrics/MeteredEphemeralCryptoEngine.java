package dev.rukoni.quantumshield.starter.metrics;

import dev.rukoni.quantumshield.spi.EncryptedPayload;
import dev.rukoni.quantumshield.spi.EncryptionContext;
import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

public final class MeteredEphemeralCryptoEngine implements EphemeralCryptoEngine {

    private final EphemeralCryptoEngine delegate;
    private final Counter encryptCounter;
    private final Counter decryptCounter;
    private final Counter errorCounter;
    private final Timer encryptTimer;
    private final Timer decryptTimer;

    public MeteredEphemeralCryptoEngine(EphemeralCryptoEngine delegate, MeterRegistry registry) {
        this.delegate = delegate;
        this.encryptCounter = registry.counter("quantum_shield_encrypt_total");
        this.decryptCounter = registry.counter("quantum_shield_decrypt_total");
        this.errorCounter = registry.counter("quantum_shield_kms_errors_total");
        this.encryptTimer = registry.timer("quantum_shield_encrypt_latency_seconds");
        this.decryptTimer = registry.timer("quantum_shield_decrypt_latency_seconds");
    }

    @Override
    public EncryptedPayload encrypt(byte[] plaintext, EncryptionContext ctx) {
        try {
            return encryptTimer.recordCallable(() -> {
                EncryptedPayload p = delegate.encrypt(plaintext, ctx);
                encryptCounter.increment();
                return p;
            });
        } catch (RuntimeException e) {
            errorCounter.increment();
            throw e;
        } catch (Exception e) {
            errorCounter.increment();
            throw new RuntimeException(e);
        }
    }

    @Override
    public byte[] decrypt(EncryptedPayload payload, EncryptionContext ctx) {
        try {
            return decryptTimer.recordCallable(() -> {
                byte[] pt = delegate.decrypt(payload, ctx);
                decryptCounter.increment();
                return pt;
            });
        } catch (RuntimeException e) {
            errorCounter.increment();
            throw e;
        } catch (Exception e) {
            errorCounter.increment();
            throw new RuntimeException(e);
        }
    }
}
