# quantum-shield-crypto-starter

Per-transaction ephemeral field-level encryption for Spring Boot — one annotation, pluggable KMS.

## Why

Static-key field encryption (Jasypt, hand-rolled converters) means one key leak retroactively compromises every row ever written. `quantum-shield` negotiates a fresh AES-256 DEK per transaction stream, so a leak exposes only that stream's window.

## Install

```kotlin
dependencies {
    implementation("dev.rukoni:starter:1.0.0")
    runtimeOnly("dev.rukoni:adapter-vault:1.0.0")     // production
    // implementation("dev.rukoni:adapter-inmemory:1.0.0") // dev/tests only
}
```

## Use

```java
@Entity
public class Customer {
    @Id @GeneratedValue Long id;

    @EphemeralSecure
    @Convert(converter = EphemeralSecureStringConverter.class)
    @Column(name = "national_id", columnDefinition = "bytea")
    private String nationalId;
}
```

```yaml
quantum-shield:
  kms:
    provider: vault
    vault:
      uri: http://vault:8200
      token: ${VAULT_TOKEN}
```

That's it. Writes are encrypted under a freshly derived DEK; reads transparently decrypt.

## Docs

- [Quickstart](docs/quickstart.md)
- [KMS adapters](docs/kms-adapters.md)
- [Observability](docs/observability.md)
- [Threat model](docs/THREAT_MODEL.md)
- [Technical plan](docs/TECHNICAL_PLAN.md)

## License

Apache-2.0
