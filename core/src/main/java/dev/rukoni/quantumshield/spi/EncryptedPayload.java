package dev.rukoni.quantumshield.spi;

import java.nio.ByteBuffer;

public record EncryptedPayload(String keyId, byte[] nonce, byte[] ciphertext, byte[] aad, long rotationEpoch) {

    public byte[] toWire() {
        byte[] keyIdBytes = keyId.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(
                Integer.BYTES + keyIdBytes.length
                        + Integer.BYTES + nonce.length
                        + Integer.BYTES + ciphertext.length
                        + Integer.BYTES + aad.length
                        + Long.BYTES);
        buf.putInt(keyIdBytes.length).put(keyIdBytes);
        buf.putInt(nonce.length).put(nonce);
        buf.putInt(ciphertext.length).put(ciphertext);
        buf.putInt(aad.length).put(aad);
        buf.putLong(rotationEpoch);
        return buf.array();
    }

    public static EncryptedPayload fromWire(byte[] wire) {
        ByteBuffer buf = ByteBuffer.wrap(wire);
        byte[] keyIdBytes = readBytes(buf);
        byte[] nonce = readBytes(buf);
        byte[] ciphertext = readBytes(buf);
        byte[] aad = readBytes(buf);
        long epoch = buf.getLong();
        return new EncryptedPayload(
                new String(keyIdBytes, java.nio.charset.StandardCharsets.UTF_8),
                nonce, ciphertext, aad, epoch);
    }

    private static byte[] readBytes(ByteBuffer buf) {
        int len = buf.getInt();
        byte[] out = new byte[len];
        buf.get(out);
        return out;
    }
}
