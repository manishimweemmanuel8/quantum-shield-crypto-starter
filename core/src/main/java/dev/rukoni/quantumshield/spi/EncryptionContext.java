package dev.emma.quantumshield.spi;

import java.nio.charset.StandardCharsets;

public record EncryptionContext(String entityName, String fieldName) {

    public byte[] toAad() {
        return (entityName + ":" + fieldName).getBytes(StandardCharsets.UTF_8);
    }
}
