package dev.rukoni.quantumshield.spi;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;

import static org.assertj.core.api.Assertions.assertThat;

class EncryptedPayloadWireTest {

    @Property(tries = 100)
    void wireRoundTrip(
            @ForAll @StringLength(min = 1, max = 64) String keyId,
            @ForAll @Size(min = 12, max = 12) byte[] nonce,
            @ForAll @Size(min = 0, max = 512) byte[] ciphertext,
            @ForAll @Size(min = 0, max = 128) byte[] aad,
            @ForAll long epoch) {
        EncryptedPayload p = new EncryptedPayload(keyId, nonce, ciphertext, aad, epoch);
        EncryptedPayload back = EncryptedPayload.fromWire(p.toWire());
        assertThat(back.keyId()).isEqualTo(keyId);
        assertThat(back.nonce()).isEqualTo(nonce);
        assertThat(back.ciphertext()).isEqualTo(ciphertext);
        assertThat(back.aad()).isEqualTo(aad);
        assertThat(back.rotationEpoch()).isEqualTo(epoch);
    }
}
