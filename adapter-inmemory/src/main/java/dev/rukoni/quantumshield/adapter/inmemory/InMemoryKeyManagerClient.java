package dev.rukoni.quantumshield.adapter.inmemory;

import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.spi.StreamKeyHandle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dev/test KeyManagerClient. NOT for production: keys live in-process.
 */
public class InMemoryKeyManagerClient implements KeyManagerClient {

    private static final Logger log = LoggerFactory.getLogger(InMemoryKeyManagerClient.class);
    private static final int KEY_BYTES = 32;

    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, byte[]> byStreamId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, byte[]> byKeyId = new ConcurrentHashMap<>();

    public InMemoryKeyManagerClient() {
        log.warn("quantum-shield: InMemoryKeyManagerClient is active — DO NOT use this provider in production.");
    }

    @Override
    public StreamKeyHandle deriveStreamKey(String streamId) {
        byte[] key = new byte[KEY_BYTES];
        random.nextBytes(key);
        byStreamId.put(streamId, key);
        byKeyId.put(streamId, key);
        return new StreamKeyHandle(streamId, key.clone());
    }

    @Override
    public StreamKeyHandle rotate(String streamId) {
        destroy(streamId);
        return deriveStreamKey(streamId);
    }

    @Override
    public void destroy(String streamId) {
        byte[] removed = byStreamId.remove(streamId);
        if (removed != null) {
            Arrays.fill(removed, (byte) 0);
        }
    }

    @Override
    public StreamKeyHandle lookup(String keyId) {
        byte[] k = byKeyId.get(keyId);
        return k == null ? null : new StreamKeyHandle(keyId, k.clone());
    }

    @Override
    public String providerName() {
        return "inmemory";
    }
}
