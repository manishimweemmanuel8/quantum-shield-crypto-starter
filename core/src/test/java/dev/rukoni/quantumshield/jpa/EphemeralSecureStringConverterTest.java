package dev.rukoni.quantumshield.jpa;

import dev.rukoni.quantumshield.adapter.inmemory.InMemoryKeyManagerClient;
import dev.rukoni.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.spi.EncryptionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EphemeralSecureStringConverterTest {

    private EphemeralSecureStringConverter converter;

    @BeforeEach
    void setUp() {
        var kms = new InMemoryKeyManagerClient();
        var registry = new StreamRegistry(kms, 60_000);
        EphemeralCryptoEngineHolder.set(new AesGcmEphemeralCryptoEngine(registry, kms));
        ConverterContext.set(new EncryptionContext("Customer", "nationalId"));
        converter = new EphemeralSecureStringConverter();
    }

    @AfterEach
    void tearDown() {
        ConverterContext.clear();
    }

    @Test
    void roundTripString() {
        byte[] db = converter.convertToDatabaseColumn("RW-12345");
        assertThat(db).isNotEmpty();
        assertThat(converter.convertToEntityAttribute(db)).isEqualTo("RW-12345");
    }

    @Test
    void nullPassesThrough() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
