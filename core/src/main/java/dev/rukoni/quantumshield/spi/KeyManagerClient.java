package dev.rukoni.quantumshield.spi;

public interface KeyManagerClient {

    StreamKeyHandle deriveStreamKey(String streamId);

    StreamKeyHandle rotate(String streamId);

    void destroy(String streamId);

    /**
     * Lookup a previously-derived key by its keyId, needed for decrypting payloads
     * written under a now-closed stream. Adapters may return null if they cannot.
     */
    StreamKeyHandle lookup(String keyId);

    String providerName();
}
