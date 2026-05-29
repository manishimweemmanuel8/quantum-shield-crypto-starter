# Observability

## Micrometer metrics

| Name | Type | Meaning |
|---|---|---|
| `quantum_shield_encrypt_total` | counter | Successful field encrypts |
| `quantum_shield_decrypt_total` | counter | Successful field decrypts |
| `quantum_shield_encrypt_latency_seconds` | timer | Per-encrypt latency |
| `quantum_shield_decrypt_latency_seconds` | timer | Per-decrypt latency |
| `quantum_shield_kms_errors_total` | counter | Failures across both paths |

## Actuator endpoints

- `GET /actuator/health` — includes a `quantumShield` component reporting KMS provider and `lastRotationAt`.
- `GET /actuator/quantumShieldRotations` — recent ring of `{streamId, keyId, at}` rotations (no key material).

## Logging

The library logs via SLF4J. Stream identity is published as MDC fields (`streamId`, `keyId`); key material is never logged.
