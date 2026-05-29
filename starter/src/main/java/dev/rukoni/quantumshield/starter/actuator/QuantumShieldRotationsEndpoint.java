package dev.rukoni.quantumshield.starter.actuator;

import dev.rukoni.quantumshield.internal.RotationLog;
import dev.rukoni.quantumshield.internal.StreamRegistry;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;

import java.util.List;
import java.util.Map;

@Endpoint(id = "quantumShieldRotations")
public class QuantumShieldRotationsEndpoint {

    private final StreamRegistry registry;

    public QuantumShieldRotationsEndpoint(StreamRegistry registry) {
        this.registry = registry;
    }

    @ReadOperation
    public Map<String, Object> rotations() {
        List<RotationLog.Entry> entries = registry.rotationLog().recent();
        return Map.of("rotations", entries);
    }
}
