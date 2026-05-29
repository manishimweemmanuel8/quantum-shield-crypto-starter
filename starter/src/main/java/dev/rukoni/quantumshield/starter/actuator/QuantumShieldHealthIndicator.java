package dev.rukoni.quantumshield.starter.actuator;

import dev.rukoni.quantumshield.internal.StreamRegistry;
import dev.rukoni.quantumshield.spi.KeyManagerClient;
import dev.rukoni.quantumshield.spi.StreamKeyHandle;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

import java.util.UUID;

public class QuantumShieldHealthIndicator implements HealthIndicator {

    private final KeyManagerClient kms;
    private final StreamRegistry registry;

    public QuantumShieldHealthIndicator(KeyManagerClient kms, StreamRegistry registry) {
        this.kms = kms;
        this.registry = registry;
    }

    @Override
    public Health health() {
        String probeId = "health-probe-" + UUID.randomUUID();
        try {
            StreamKeyHandle h = kms.deriveStreamKey(probeId);
            try {
                Health.Builder b = Health.up()
                        .withDetail("kmsProvider", kms.providerName());
                if (registry.rotationLog().lastRotationAt() != null) {
                    b.withDetail("lastRotationAt", registry.rotationLog().lastRotationAt().toString());
                }
                return b.build();
            } finally {
                h.zeroize();
                kms.destroy(probeId);
            }
        } catch (Exception e) {
            return Health.down(e).withDetail("kmsProvider", kms.providerName()).build();
        }
    }
}
