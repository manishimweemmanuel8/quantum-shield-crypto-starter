package dev.rukoni.quantumshield.crypto;

public class CryptoFailureException extends RuntimeException {
    public CryptoFailureException(String msg) { super(msg); }
    public CryptoFailureException(String msg, Throwable cause) { super(msg, cause); }
}
