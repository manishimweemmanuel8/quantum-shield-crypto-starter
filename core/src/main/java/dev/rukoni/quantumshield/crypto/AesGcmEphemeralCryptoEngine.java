package dev.rukoni.quantumshield.crypto;

import dev.rukoni.quantumshield.internal.KeyRotationStream;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.spi.EncryptedPayload;
import dev.rukoni.quantumshield.spi.EncryptionContext;
import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.spi.StreamKeyHandle;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

public final class AesGcmEphemeralCryptoEngine implements EphemeralCryptoEngine {

    private static final String ALG = "AES";
    private static final String TRANSFORM = "AES/GCM/NoPadding";
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final StreamRegistry streams;
    private final KeyManagerClient kms;
    private final SecureRandom random = new SecureRandom();

    public AesGcmEphemeralCryptoEngine(StreamRegistry streams, KeyManagerClient kms) {
        this.streams = streams;
        this.kms = kms;
    }

    @Override
    public EncryptedPayload encrypt(byte[] plaintext, EncryptionContext ctx) {
        KeyRotationStream stream = streams.current();
        StreamKeyHandle handle = stream.handle();
        byte[] aad = ctx.toAad();
        byte[] nonce = new byte[NONCE_BYTES];
        random.nextBytes(nonce);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(handle.key(), ALG), new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(aad);
            byte[] ciphertext = cipher.doFinal(plaintext);
            return new EncryptedPayload(handle.keyId(), nonce, ciphertext, aad, stream.createdAt().toEpochMilli());
        } catch (GeneralSecurityException e) {
            throw new CryptoFailureException("encrypt failed", e);
        }
    }

    @Override
    public byte[] decrypt(EncryptedPayload payload, EncryptionContext ctx) {
        byte[] aad = ctx.toAad();
        if (!Arrays.equals(aad, payload.aad())) {
            throw new CryptoFailureException("AAD mismatch (entity/field rebind)");
        }
        try (StreamKeyHandle handle = kms.lookup(payload.keyId())) {
            if (handle == null) {
                throw new CryptoFailureException("no key material for keyId=" + payload.keyId());
            }
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(handle.key(), ALG), new GCMParameterSpec(TAG_BITS, payload.nonce()));
            cipher.updateAAD(aad);
            return cipher.doFinal(payload.ciphertext());
        } catch (GeneralSecurityException e) {
            throw new CryptoFailureException("decrypt failed", e);
        }
    }
}
