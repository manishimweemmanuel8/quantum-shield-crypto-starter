package dev.rukoni.quantumshield.internal;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Bounded ring of recent stream rotations exposed by the Actuator endpoint.
 */
public final class RotationLog {

    public record Entry(String streamId, String keyId, Instant at) {}

    private final int capacity;
    private final Deque<Entry> entries = new ArrayDeque<>();

    public RotationLog(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void record(String streamId, String keyId) {
        if (entries.size() == capacity) {
            entries.removeFirst();
        }
        entries.addLast(new Entry(streamId, keyId, Instant.now()));
    }

    public synchronized List<Entry> recent() {
        return new ArrayList<>(entries);
    }

    public synchronized Instant lastRotationAt() {
        return entries.isEmpty() ? null : entries.peekLast().at();
    }
}
