package dev.rukoni.quantumshield.adapter.vault;

import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.spi.StreamKeyHandle;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vault Transit-backed KMS adapter.
 *
 * deriveStreamKey: calls {@code transit/datakey/plaintext/<keyName>} to obtain a one-shot DEK
 * (plaintext returned only this once; the wrapped form, {@code ciphertext}, is what would be
 * persisted if cross-stream lookup were needed — for ephemeral per-tx use we keep the plaintext
 * DEK in memory only for the stream's lifetime).
 *
 * destroy: zeroizes local copies. Vault Transit DEKs are stateless server-side so nothing to
 * call there.
 */
public class VaultTransitKeyManagerClient implements KeyManagerClient {

    private final VaultTemplate vault;
    private final String transitMount;
    private final String keyName;
    private final ConcurrentHashMap<String, byte[]> liveKeys = new ConcurrentHashMap<>();

    public VaultTransitKeyManagerClient(VaultTemplate vault, String transitMount, String keyName) {
        this.vault = vault;
        this.transitMount = transitMount;
        this.keyName = keyName;
    }

    @Override
    public StreamKeyHandle deriveStreamKey(String streamId) {
        VaultResponse resp = vault.write(transitMount + "/datakey/plaintext/" + keyName,
                Map.of("bits", 256));
        if (resp == null || resp.getData() == null) {
            throw new IllegalStateException("Vault transit returned no data");
        }
        Object plaintextB64 = resp.getData().get("plaintext");
        if (plaintextB64 == null) {
            throw new IllegalStateException("Vault transit response missing plaintext");
        }
        byte[] key = Base64.getDecoder().decode(plaintextB64.toString());
        liveKeys.put(streamId, key);
        return new StreamKeyHandle(streamId, key.clone());
    }

    @Override
    public StreamKeyHandle rotate(String streamId) {
        destroy(streamId);
        return deriveStreamKey(streamId);
    }

    @Override
    public void destroy(String streamId) {
        byte[] removed = liveKeys.remove(streamId);
        if (removed != null) {
            Arrays.fill(removed, (byte) 0);
        }
    }

    @Override
    public StreamKeyHandle lookup(String keyId) {
        byte[] k = liveKeys.get(keyId);
        return k == null ? null : new StreamKeyHandle(keyId, k.clone());
    }

    @Override
    public String providerName() {
        return "vault-transit";
    }
}
