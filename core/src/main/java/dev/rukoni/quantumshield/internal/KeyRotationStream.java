package dev.rukoni.quantumshield.internal;

import dev.rukoni.quantumshield.spi.StreamKeyHandle;

import java.time.Instant;

public final class KeyRotationStream {

    private final String streamId;
    private final StreamKeyHandle handle;
    private final Instant createdAt;
    private final long ttlMillis;

    public KeyRotationStream(String streamId, StreamKeyHandle handle, long ttlMillis) {
        this.streamId = streamId;
        this.handle = handle;
        this.createdAt = Instant.now();
        this.ttlMillis = ttlMillis;
    }

    public String streamId() {
        return streamId;
    }

    public StreamKeyHandle handle() {
        return handle;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public long ttlMillis() {
        return ttlMillis;
    }

    public boolean expired() {
        return Instant.now().toEpochMilli() - createdAt.toEpochMilli() > ttlMillis;
    }
}
