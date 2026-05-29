package dev.rukoni.quantumshield.jpa;

import dev.rukoni.quantumshield.spi.EncryptionContext;

/**
 * Thread-local hint set by Hibernate event listeners before a field-level
 * convert runs, so the converter can bind ciphertext to entity+field via AAD.
 * Defaults to an "unknown" context when no listener has populated it (e.g. tests).
 */
public final class ConverterContext {

    private static final ThreadLocal<EncryptionContext> CURRENT = new ThreadLocal<>();
    private static final EncryptionContext DEFAULT = new EncryptionContext("unknown", "unknown");

    private ConverterContext() {}

    public static void set(EncryptionContext ctx) {
        CURRENT.set(ctx);
    }

    public static void clear() {
        CURRENT.remove();
    }

    public static EncryptionContext current() {
        EncryptionContext c = CURRENT.get();
        return c != null ? c : DEFAULT;
    }
}
