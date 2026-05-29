# Threat Model — quantum-shield-crypto-starter

## Scope

This document covers the runtime threat surface of the `quantum-shield-crypto-starter` library and the wire format of the data it produces. It does **not** cover the security of the consumer application, the KMS itself, the database, or the operating system.

## Assets

- **Plaintext field values** (e.g. national IDs) held briefly in JVM heap during `encrypt`/`decrypt`.
- **Ephemeral DEKs** (32-byte AES-256 keys) held in JVM heap for the lifetime of a transaction stream.
- **EncryptedPayload bytes** persisted to the consumer's database.
- **KMS credentials** (Vault token, AWS IAM, etc.) — owned by the consumer; the library only forwards.

## Trust boundaries

```
[Consumer app code]  --calls-->  [quantum-shield engine]  --calls-->  [KMS adapter]  --network-->  [KMS]
                                          |
                                          v
                                 [JPA AttributeConverter]
                                          |
                                          v
                                  [Consumer database]
```

The library trusts: the JVM, JCA provider, KMS adapter, and the consumer's transaction boundaries. The library does **not** trust: the database (ciphertext only), logs (filtered), or process memory dumps (best-effort scrub).

## Threats and mitigations

| # | Threat | Mitigation |
|---|--------|-----------|
| T1 | Database dump leaks plaintext | All `@EphemeralSecure` fields stored as AES-256-GCM ciphertext; per-transaction key. |
| T2 | Single KMS key leak retroactively decrypts all rows | Per-transaction-stream ephemeral DEKs; one DEK exposes only writes within its stream's TTL. |
| T3 | Cross-field swap (attacker moves ciphertext between rows/fields) | AAD binds ciphertext to `entityName:fieldName`; mismatched AAD fails decrypt with `CryptoFailureException`. |
| T4 | Bit-flip / chosen-ciphertext tamper | AES-GCM 128-bit auth tag verified by JCA in constant time. |
| T5 | Nonce reuse under the same key | 96-bit random nonce per write from `SecureRandom`; per-transaction key keeps total writes-per-key small (< 2^32 safety margin). |
| T6 | Key material leaks via logs | SLF4J MDC carries only `streamId`/`keyId`; engine never logs DEKs or plaintext. Consumers wire the redacting filter. |
| T7 | Key material lingers in heap after use | `StreamKeyHandle.zeroize()` overwrites + nulls; `StreamRegistry.close()` triggers on tx commit/rollback. Best-effort — not a guarantee against memory forensics. |
| T8 | Compromised KMS adapter returns attacker-chosen key | Library trusts the adapter; consumers must audit adapter sources and KMS policy. |
| T9 | Replayed ciphertext from older row | Out of scope — application-layer concern; library guarantees ciphertext integrity, not freshness. |
| T10 | Side-channel timing on tag compare | JCA `Cipher.doFinal` performs constant-time tag verification. |
| T11 | In-memory adapter accidentally enabled in production | Loud `WARN` at startup; documentation explicitly forbids. |
| T12 | Schema/key rotation breaks historical reads | `EncryptedPayload` carries `keyId`; adapters expected to support `lookup(keyId)` for the rotation window. Beyond that, application-level re-encryption required. |

## Out of scope (consumer responsibility)

- KMS authentication and authorization policy (Vault policies, IAM, etc.).
- Database access controls and at-rest encryption of the column itself.
- Backup encryption and rotation cadence.
- Network transport between application and KMS (TLS).
- Multi-tenant key segregation.

## Known limitations

- The default `InMemoryKeyManagerClient` retains key material in process memory and is suitable only for development and tests.
- AAD includes `entityName:fieldName` but not the row's primary key, so two rows of the same entity/field are interchangeable at the ciphertext level. Add row identity to the converter context if your threat model requires per-row binding.
- Heap zeroization is best-effort and cannot defend against a determined attacker with memory access (rooted host, JVM heap dump).
