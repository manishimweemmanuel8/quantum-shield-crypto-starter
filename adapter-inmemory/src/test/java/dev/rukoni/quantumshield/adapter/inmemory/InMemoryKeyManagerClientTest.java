package dev.rukoni.quantumshield.adapter.inmemory;

import dev.rukoni.quantumshield.spi.StreamKeyHandle;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryKeyManagerClientTest {

    @Test
    void deriveProducesUnique32ByteKey() {
        InMemoryKeyManagerClient kms = new InMemoryKeyManagerClient();
        StreamKeyHandle a = kms.deriveStreamKey("s1");
        StreamKeyHandle b = kms.deriveStreamKey("s2");
        assertThat(a.key()).hasSize(32);
        assertThat(b.key()).hasSize(32);
        assertThat(a.key()).isNotEqualTo(b.key());
    }

    @Test
    void lookupReturnsSameMaterialUntilDestroy() {
        InMemoryKeyManagerClient kms = new InMemoryKeyManagerClient();
        StreamKeyHandle a = kms.deriveStreamKey("s1");
        StreamKeyHandle lookup = kms.lookup("s1");
        assertThat(lookup).isNotNull();
        assertThat(lookup.key()).isEqualTo(a.key());

        kms.destroy("s1");
        // lookup uses byKeyId which is retained for decrypting historical writes
        StreamKeyHandle stillThere = kms.lookup("s1");
        assertThat(stillThere).isNotNull();
    }

    @Test
    void rotateReplacesKey() {
        InMemoryKeyManagerClient kms = new InMemoryKeyManagerClient();
        StreamKeyHandle a = kms.deriveStreamKey("s1");
        byte[] originalKey = a.key().clone();
        StreamKeyHandle b = kms.rotate("s1");
        assertThat(b.key()).isNotEqualTo(originalKey);
    }
}
