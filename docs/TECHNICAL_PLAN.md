# Project Tech Plan

# Project Description

- **Name:** quantum-shield-crypto-starter
- **Summary:** A Spring Boot starter that provides ephemeral, field-level encryption via a simple `@EphemeralSecure` annotation, negotiating zero-knowledge per-transaction key rotations with a pluggable key manager so no two writes to the database are ever encrypted with the same key.

---

# Architecture & Tech Stack

- **Front end:** N/A — this is a backend library. A small `sample-app/` subproject (a vanilla Spring Boot service with a couple of REST endpoints and JPA entities) acts as the live demo. A static docs site (MkDocs Material, published to GitHub Pages) hosts user-facing documentation.
- **Back end:** Java 21 + Spring Boot 3.x. Packaged as a `spring-boot-starter` using `AutoConfiguration` + `@ConfigurationProperties` + `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.
- **Database:** No database is bundled. The library integrates at the JPA layer via a Hibernate `AttributeConverter`, so consumers keep whatever store they already use. Postgres is the recommended example because of its mature `bytea` handling and wide enterprise adoption.
- **API style:** Annotation-driven SPI. The public surface is `@EphemeralSecure` (the field annotation), `EphemeralCryptoEngine` (the core encrypt/decrypt service), and `KeyManagerClient` (the pluggable adapter SPI, with default implementation against HashiCorp Vault Transit).
- **Infra notes:** Built and published with Gradle (Kotlin DSL) to Maven Central via Sonatype OSSRH. GPG-signed artifacts. GitHub Actions for CI/CD. No runtime authentication of its own — it delegates trust to whichever KMS the consumer wires in.

---

# Project Goals

- **Primary goal:** Make per-transaction, ephemeral field-level encryption a one-annotation decision for any Spring Boot team that already uses JPA.
- **Success criteria:**
    - `@EphemeralSecure` on a JPA field transparently encrypts/decrypts with a fresh key per transaction stream.
    - Pluggable `KeyManagerClient` SPI with a working Vault Transit adapter.
    - Zero-knowledge guarantee: key material never logged, never persisted, never cached past its TTL.
    - Library published to Maven Central with a runnable sample app and quickstart docs (the deployed MVP).
- **MVP scope:**
    - `@EphemeralSecure` annotation + `AttributeConverter` wiring.
    - AES-256-GCM `EphemeralCryptoEngine`.
    - `KeyManagerClient` SPI + Vault Transit default adapter.
    - Spring Boot autoconfiguration + `QuantumShieldProperties`.
    - Micrometer metrics + Actuator health indicator.
    - Sample app + README quickstart.

---

# Target Users & Business Problem

- **Users:** Backend engineers and platform/security teams building Spring Boot services that store regulated data — banking identifiers, national registry IDs, KYC payloads, healthcare references.
- **Pain point:** Existing solutions (Jasypt, hand-rolled converters, ad-hoc Vault calls) lean on a small set of static, long-lived keys. A single key leak retroactively compromises every row ever written.
- **Value:** A one-annotation drop-in that ensures every write uses a freshly negotiated ephemeral key, so a compromised key only exposes the small window of data written under it — not the entire history.

---

# Competitive / Market Research

- **Competitors:**
    - **Jasypt / `jasypt-spring-boot`:** Mature but built around static, configured master keys. No per-transaction rotation, no zero-knowledge negotiation.
    - **Vault Transit used directly:** Powerful but requires every team to hand-roll JPA integration, key lifecycle handling, and observability.
- **Differentiation:** The combination of (a) annotation-level developer ergonomics, (b) per-transaction-stream ephemeral keys, and (c) a pluggable KMS SPI rather than a single hardcoded provider. None of the competitors deliver all three.

---

# User Stories

- **MVP user stories:**
    - As a backend developer, I can annotate a JPA field with `@EphemeralSecure` so that the value is transparently encrypted at write and decrypted at read.
    - As a platform engineer, I can configure `quantum-shield.kms.provider=vault` in `application.yml` so that the starter wires up the Vault Transit adapter with no additional code.
    - As a security engineer, I can confirm via Actuator and Micrometer metrics that key rotations are happening per transaction stream so that I have evidence for audits.
- **Stretch stories:**
    - As a developer, I can swap to an AWS KMS adapter by changing one property.
    - As an operator, I can enable a hybrid post-quantum mode (Kyber + AES-GCM) for forward-secrecy-sensitive fields.

---

# UI / Feature Set

- **Core user flows (developer-facing, not end-user-facing):**
    - Add the starter dependency, annotate a field, run the app — encryption is live.
    - Configure a KMS provider in `application.yml`.
    - Inspect key rotation activity via Actuator + Micrometer.
- **Essential UI components (developer surfaces):**
    - The `@EphemeralSecure` annotation.
    - `QuantumShieldProperties` (typed config).
    - Actuator endpoints: `/actuator/quantum-shield/health`, `/actuator/quantum-shield/rotations`.
- **Feature highlights:**
    - Per-transaction ephemeral key derivation.
    - Pluggable KMS SPI (Vault Transit by default).
    - Built-in Micrometer metrics and structured, redacted SLF4J logging.

---

# Data Model & Schema Design

- **Entities (internal to the library — consumers see only ciphertext bytes in their own columns):**
    - **EncryptedPayload:** the wire/storage format — `keyId`, `nonce`, `ciphertext`, `aad`, `rotationEpoch`.
    - **KeyRotationStream:** an in-memory descriptor of an active transaction-scoped key stream — `streamId`, `kmsRef`, `createdAt`, `ttl`.
    - **AuditEvent:** an optional, opt-in audit record — `id`, `op` (encrypt/decrypt/rotate), `fieldRef`, `streamId`, `ts`.
- **Relationships:**
    - One `KeyRotationStream` produces many `EncryptedPayload`s (1..N) during its TTL.
    - One `KeyRotationStream` produces many `AuditEvent`s (1..N).
- **Draft schema (logical, library-internal):**

    ```
    EncryptedPayload(keyId, nonce, ciphertext, aad, rotationEpoch)
    KeyRotationStream(streamId, kmsRef, createdAt, ttl)
    AuditEvent(id, op, fieldRef, streamId, ts)
    ```

---

# API Design

Because this is a library, the "API" is the SPI surface that consumers and adapter authors program against, plus the Actuator endpoints exposed at runtime.

| Route / Method | Kind | Purpose | Auth | Body / Input | Response / Output |
| --- | --- | --- | --- | --- | --- |
| `EphemeralCryptoEngine.encrypt(plaintext, ctx)` | Java API | Encrypt a field value within the current transaction's stream | N/A | `byte[]`, `EncryptionContext` | `EncryptedPayload` |
| `EphemeralCryptoEngine.decrypt(payload, ctx)` | Java API | Decrypt a previously encrypted payload | N/A | `EncryptedPayload`, `EncryptionContext` | `byte[]` |
| `KeyManagerClient.deriveStreamKey(streamId)` | SPI | Derive an ephemeral DEK for a new transaction stream | KMS-native | `streamId` | `StreamKeyHandle` |
| `KeyManagerClient.rotate(streamId)` | SPI | Force rotation of the current stream key | KMS-native | `streamId` | `StreamKeyHandle` |
| `KeyManagerClient.destroy(streamId)` | SPI | Zeroize and release key material | KMS-native | `streamId` | `void` |
| `GET /actuator/quantum-shield/health` | HTTP | Health of KMS connectivity and crypto engine | Actuator-secured | — | `{ status, kmsProvider, lastRotationAt }` |
| `GET /actuator/quantum-shield/rotations` | HTTP | Recent rotation activity for ops | Actuator-secured | — | `{ rotations: [...] }` |

---

# Security Considerations

- **Auth:** None at the library layer; the library delegates to the KMS adapter's native auth (Vault token, AWS IAM, etc.).
- **Authorization:** Adapter-level — e.g., Vault policies that restrict which services can derive keys under which transit mounts.
- **Best practices:**
    - Zero-knowledge negotiation: raw key material never logged, never serialized, never cached past stream TTL.
    - AES-256-GCM with unique nonces per write; AAD binds ciphertext to entity + field name to prevent cross-field swaps.
    - Constant-time comparisons for any auth-tag-adjacent checks.
    - Byte-array scrubbing (overwrite + null) after use.
    - FIPS-mode-friendly: works against BouncyCastle FIPS and the JDK's FIPS provider.
    - SLF4J log filters redact any field that flows through `EphemeralCryptoEngine`.
    - Dependency scanning via GitHub Dependabot + OWASP Dependency-Check in CI.

---

# Performance Considerations

- **Client performance (library hot path):**
    - Per-transaction stream key cached only for the duration of the transaction; TTL-bounded.
    - Async pre-derivation of the next stream's key to amortize KMS latency.
    - Target: < 200 µs per field encrypt on commodity x86-64 hardware (verified by JMH benchmarks in `benchmarks/`).
- **Caching plan:**
    - Bounded, per-stream key cache (Caffeine) with strict TTL and explicit eviction on transaction commit/rollback.
    - No cross-transaction key reuse — by design.

---

# Testing Strategy

- **Unit tests:** JUnit 5 + Mockito for the crypto engine, annotation processor, autoconfiguration, and per-adapter logic. Property-based tests (jqwik) for encrypt/decrypt round-trips.
- **Integration and E2E tests:**
    - Testcontainers spinning up Vault in dev mode for the Vault adapter.
    - Testcontainers Postgres for the JPA `AttributeConverter` path.
    - ArchUnit tests enforcing SPI boundaries (no internal package leakage).
    - PIT mutation testing on the crypto engine to catch tests that pass for the wrong reasons.
- **Tools:** JUnit 5, Mockito, AssertJ, Testcontainers, jqwik, ArchUnit, PIT.

---

# Analytics & Observability

- **Error tracking:** Structured SLF4J logging with redaction. Consumers can wire Sentry or their own appender; the starter exposes a `QuantumShieldErrorListener` SPI for hooking into encrypt/decrypt failures.
- **Usage analytics:** Micrometer counters and timers — `quantum_shield_encrypt_total`, `quantum_shield_decrypt_total`, `quantum_shield_rotation_latency_seconds`, `quantum_shield_kms_errors_total`.
- **Performance monitoring:** Micrometer timers around every KMS call plus JMH benchmark suite run in CI with regression thresholds.
- **Logging:** SLF4J with MDC fields for `streamId` and `keyId` (never key material). A built-in filter strips any annotated field's plaintext from logs.
- **Stretch goal:** A ready-made Grafana dashboard JSON shipped in `docs/grafana/` so operators can drop it in.

---

# Branching Strategy

- **Main branch:** `main` is always releasable; protected; only updated via reviewed PRs.
- **Development branch:** Trunk-based — no long-lived `develop` branch. PRs merge straight to `main` behind CI.
- **Feature branches:** Short-lived `feat/<topic>` or `fix/<topic>` branches, one PR per logical change.
- **Pull requests:** Required for all merges; at least one approval; CI (build, tests, mutation tests, OWASP scan) must pass.
- **Commit conventions:** Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `refactor:`, `test:`) — drives automated changelog generation.
- **Release process:** Semver tags (`vX.Y.Z`) on `main` trigger a GitHub Actions release workflow that builds, signs, and publishes to Maven Central.

---

# Deployment Plan

- **Hosting:**
    - Library artifacts: Maven Central (via Sonatype OSSRH).
    - Docs site: GitHub Pages.
    - Source: GitHub.
- **CI/CD:** GitHub Actions — matrix build across JDK 21 and 25-ea; runs tests, mutation tests, dependency scan; on tag, signs artifacts with GPG and publishes to OSSRH.
- **Secrets:** GPG signing key, OSSRH credentials, and GitHub Pages deploy token stored as GitHub Actions encrypted secrets. No production secrets exist for the library itself — KMS credentials are the consumer's responsibility.

---

# Project Timeline & Milestones

- **Week 1–2:** Repo skeleton, Gradle multi-module setup (`core`, `starter`, `adapter-vault`, `sample-app`, `benchmarks`), `@EphemeralSecure` annotation + `AttributeConverter` wiring, `QuantumShieldProperties`, autoconfiguration class.
- **Week 3–4:** `EphemeralCryptoEngine` (AES-256-GCM), `KeyManagerClient` SPI, Vault Transit adapter, unit + property-based tests.
- **Week 5–6:** Sample app, Testcontainers integration tests, JMH benchmarks, Micrometer metrics, Actuator endpoints, threat model document.
- **Week 7–8:** Docs site (MkDocs Material on GitHub Pages), Maven Central release pipeline, external security review, v1.0.0 tag.

---

# Future Roadmap

- **Non-MVP features:**
    - AWS KMS adapter.
    - GCP KMS adapter.
    - Azure Key Vault adapter.
    - Post-quantum hybrid mode (Kyber/Dilithium + AES-GCM).
    - Kotlin DSL for configuration.
    - R2DBC support for reactive stacks.
    - MongoDB / Spring Data NoSQL converters.
    - CLI tool for offline re-encryption / key migration.

---

# Documentation & Developer Experience

- **README:** Quickstart (add dependency → annotate field → set one property → run), supported KMS providers, link to threat model, link to full docs site.
- **API Docs:** Javadoc published to GitHub Pages on every release. MkDocs Material site for narrative docs (quickstart, threat model, KMS adapter authoring guide, observability guide). A Postman collection is not applicable (no public HTTP API beyond Actuator), but the Actuator endpoints are documented with example responses.

---

*Use this document to move tickets along as the project progresses.*
