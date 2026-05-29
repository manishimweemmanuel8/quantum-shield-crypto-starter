# Quickstart

## 1. Add the starter

```kotlin
dependencies {
    implementation("dev.emma:starter:1.0.0")
    // pick one adapter:
    implementation("dev.emma:adapter-inmemory:1.0.0") // dev/test only
    // runtimeOnly("dev.emma:adapter-vault:1.0.0")    // production
}
```

## 2. Annotate a JPA field

```java
import dev.emma.quantumshield.EphemeralSecure;
import dev.emma.quantumshield.jpa.EphemeralSecureStringConverter;
import jakarta.persistence.*;

@Entity
public class Customer {
    @Id @GeneratedValue Long id;

    @EphemeralSecure
    @Convert(converter = EphemeralSecureStringConverter.class)
    @Column(name = "national_id", columnDefinition = "bytea")
    private String nationalId;
}
```

## 3. Configure a KMS provider

```yaml
quantum-shield:
  kms:
    provider: vault          # or 'inmemory' for dev
    vault:
      uri: http://vault:8200
      token: ${VAULT_TOKEN}
      transit-mount: transit
      key-name: quantum-shield
```

That's it — writes are encrypted with a freshly derived per-transaction DEK; reads transparently decrypt.
