# quantum-shield-crypto-starter

A Spring Boot starter that provides **per-transaction, ephemeral field-level encryption** via a single `@EphemeralSecure` annotation.

- AES-256-GCM with a fresh DEK per transaction stream.
- Pluggable `KeyManagerClient` SPI — ships with HashiCorp Vault Transit and an in-memory dev adapter.
- Spring Boot autoconfiguration; Micrometer metrics; Actuator endpoints.
- Zero-knowledge: key material is never logged, never persisted, never cached past stream TTL.

See the [Quickstart](quickstart.md) to get going in three steps.
