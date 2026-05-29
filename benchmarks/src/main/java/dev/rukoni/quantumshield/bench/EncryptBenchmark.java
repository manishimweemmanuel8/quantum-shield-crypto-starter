package dev.emma.quantumshield.bench;

import dev.emma.quantumshield.adapter.inmemory.InMemoryKeyManagerClient;
import dev.emma.quantumshield.crypto.AesGcmEphemeralCryptoEngine;
import dev.emma.quantumshield.internal.StreamRegistry;
import dev.emma.quantumshield.spi.EncryptedPayload;
import dev.emma.quantumshield.spi.EncryptionContext;
import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 2)
@Fork(1)
public class EncryptBenchmark {

    private AesGcmEphemeralCryptoEngine engine;
    private EncryptionContext ctx;
    private byte[] plaintext;
    private EncryptedPayload sample;

    @Setup
    public void setUp() {
        var kms = new InMemoryKeyManagerClient();
        var registry = new StreamRegistry(kms, 60_000);
        engine = new AesGcmEphemeralCryptoEngine(registry, kms);
        ctx = new EncryptionContext("Customer", "nationalId");
        plaintext = "RW-12345-some-realistic-value".getBytes();
        sample = engine.encrypt(plaintext, ctx);
    }

    @Benchmark
    public EncryptedPayload encrypt() {
        return engine.encrypt(plaintext, ctx);
    }

    @Benchmark
    public byte[] decrypt() {
        return engine.decrypt(sample, ctx);
    }
}
