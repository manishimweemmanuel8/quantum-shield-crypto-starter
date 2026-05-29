package dev.rukoni.quantumshield.jpa;

import dev.rukoni.quantumshield.spi.EncryptedPayload;
import dev.rukoni.quantumshield.spi.EncryptionContext;
import dev.rukoni.quantumshield.spi.EphemeralCryptoEngine;
import jakarta.persistence.AttributeConverter;

import java.nio.charset.StandardCharsets;

/**
 * Hibernate AttributeConverter for String fields annotated with {@code @EphemeralSecure}.
 * The engine is supplied through {@link EphemeralCryptoEngineHolder} because JPA instantiates
 * converters reflectively without Spring's help.
 */
public class EphemeralSecureStringConverter implements AttributeConverter<String, byte[]> {

    @Override
    public byte[] convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        EphemeralCryptoEngine engine = EphemeralCryptoEngineHolder.require();
        EncryptionContext ctx = ConverterContext.current();
        EncryptedPayload payload = engine.encrypt(attribute.getBytes(StandardCharsets.UTF_8), ctx);
        return payload.toWire();
    }

    @Override
    public String convertToEntityAttribute(byte[] dbData) {
        if (dbData == null) {
            return null;
        }
        EphemeralCryptoEngine engine = EphemeralCryptoEngineHolder.require();
        EncryptionContext ctx = ConverterContext.current();
        byte[] plaintext = engine.decrypt(EncryptedPayload.fromWire(dbData), ctx);
        return new String(plaintext, StandardCharsets.UTF_8);
    }
}
