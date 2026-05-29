package dev.rukoni.quantumshield.spi;

public interface EphemeralCryptoEngine {

    EncryptedPayload encrypt(byte[] plaintext, EncryptionContext ctx);

    byte[] decrypt(EncryptedPayload payload, EncryptionContext ctx);
}
