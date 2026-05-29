package dev.rukoni.quantumshield.spi;

public interface QuantumShieldErrorListener {

    enum Operation { ENCRYPT, DECRYPT, ROTATE, DERIVE }

    void onError(Operation op, EncryptionContext ctx, Throwable error);
}
