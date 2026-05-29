package dev.rukoni.quantumshield.jpa;

import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Bridge between Spring-managed {@link EphemeralCryptoEngine} and JPA-instantiated converters.
 * The starter sets the engine once during autoconfiguration.
 */
public final class EphemeralCryptoEngineHolder {

    private static final AtomicReference<EphemeralCryptoEngine> REF = new AtomicReference<>();

    private EphemeralCryptoEngineHolder() {}

    public static void set(EphemeralCryptoEngine engine) {
        REF.set(engine);
    }

    public static EphemeralCryptoEngine require() {
        EphemeralCryptoEngine e = REF.get();
        if (e == null) {
            throw new IllegalStateException(
                    "EphemeralCryptoEngine not initialized — is the quantum-shield starter on the classpath?");
        }
        return e;
    }
}
