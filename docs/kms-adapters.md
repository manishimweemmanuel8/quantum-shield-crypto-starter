# KMS Adapters

The starter selects an adapter via `quantum-shield.kms.provider`.

## Built-in

| Provider | Module | Use |
|---|---|---|
| `inmemory` | `adapter-inmemory` | Dev / tests only. Keys live in JVM heap. Logs a loud WARN at startup. |
| `vault` | `adapter-vault` | Production. Backed by HashiCorp Vault Transit (`transit/datakey/plaintext/<key>`). |

## Authoring a custom adapter

Implement `dev.rukoni.quantumshield.spi.KeyManagerClient`:

```java
public interface KeyManagerClient {
    StreamKeyHandle deriveStreamKey(String streamId);
    StreamKeyHandle rotate(String streamId);
    void destroy(String streamId);
    StreamKeyHandle lookup(String keyId);
    String providerName();
}
```

Register your bean with `@ConditionalOnProperty(prefix="quantum-shield.kms", name="provider", havingValue="<your-id>")` and place an `AutoConfiguration.imports` entry in your module.
