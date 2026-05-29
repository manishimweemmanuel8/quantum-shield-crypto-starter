package dev.rukoni.quantumshield.spi;

import java.util.Arrays;

public final class StreamKeyHandle implements AutoCloseable {

    private final String keyId;
    private final byte[] key;
    private boolean zeroized;

    public StreamKeyHandle(String keyId, byte[] key) {
        this.keyId = keyId;
        this.key = key;
    }

    public String keyId() {
        return keyId;
    }

    public byte[] key() {
        if (zeroized) {
            throw new IllegalStateException("key handle already zeroized");
        }
        return key;
    }

    public void zeroize() {
        if (!zeroized) {
            Arrays.fill(key, (byte) 0);
            zeroized = true;
        }
    }

    @Override
    public void close() {
        zeroize();
    }
}
