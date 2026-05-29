package dev.rukoni.quantumshield.internal;

import dev.rukoni.quantumshield.spi.KeyManagerClient;

import java.util.UUID;

/**
 * Per-thread (transaction-scoped) registry of the active KeyRotationStream.
 * The starter binds this to Spring's TransactionSynchronizationManager so
 * commit/rollback triggers stream destruction.
 */
public final class StreamRegistry {

    private static final ThreadLocal<KeyRotationStream> CURRENT = new ThreadLocal<>();

    private final KeyManagerClient kms;
    private final long ttlMillis;
    private final RotationLog rotationLog;

    public StreamRegistry(KeyManagerClient kms, long ttlMillis) {
        this(kms, ttlMillis, new RotationLog(128));
    }

    public StreamRegistry(KeyManagerClient kms, long ttlMillis, RotationLog rotationLog) {
        this.kms = kms;
        this.ttlMillis = ttlMillis;
        this.rotationLog = rotationLog;
    }

    public RotationLog rotationLog() {
        return rotationLog;
    }

    public KeyRotationStream current() {
        KeyRotationStream s = CURRENT.get();
        if (s == null || s.expired()) {
            if (s != null) {
                kms.destroy(s.streamId());
            }
            s = open();
        }
        return s;
    }

    public KeyRotationStream open() {
        String streamId = UUID.randomUUID().toString();
        KeyRotationStream s = new KeyRotationStream(streamId, kms.deriveStreamKey(streamId), ttlMillis);
        CURRENT.set(s);
        rotationLog.record(streamId, s.handle().keyId());
        return s;
    }

    public void close() {
        KeyRotationStream s = CURRENT.get();
        if (s != null) {
            try {
                kms.destroy(s.streamId());
            } finally {
                s.handle().zeroize();
                CURRENT.remove();
            }
        }
    }
}
