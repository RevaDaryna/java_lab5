package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class JavaServerLogRepository {

    private static final Map<String, List<String>> LOGS = Map.of(
            "srv-01", List.of(
                    "INFO Server started\nINFO Listening on port 8080\nWARN High memory usage",
                    "INFO Request processed\nERROR Database connection lost\nWARN Retrying connection",
                    "INFO Connection restored\nINFO Request processed",
                    "ERROR Disk quota exceeded\nERROR Write failed\nWARN Cleanup scheduled",
                    "INFO Cleanup finished",
                    "WARN Slow response from cache\nINFO Request processed"),
            "srv-02", List.of(
                    "INFO Server started\nERROR Configuration missing",
                    "WARN Using default configuration"));

    private final long minDelayMs;
    private final long maxDelayMs;

    public JavaServerLogRepository() {
        this(150, 250);
    }

    public JavaServerLogRepository(long minDelayMs, long maxDelayMs) {
        if (minDelayMs < 0 || maxDelayMs < minDelayMs) {
            throw new IllegalArgumentException("Invalid delay range");
        }
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
    }

    public @Nullable String fetchLogChunk(String serverId, int chunkIndex) {
        Objects.requireNonNull(serverId, "Server ID required");
        simulateIoDelay();

        List<String> chunks = LOGS.get(serverId);
        if (chunks == null || chunkIndex < 0 || chunkIndex >= chunks.size()) {
            return null;
        }
        return chunks.get(chunkIndex);
    }

    public String getClusterRegion() {
        return "EU-WEST-COMSYS";
    }

    private void simulateIoDelay() {
        long delay = ThreadLocalRandom.current().nextLong(minDelayMs, maxDelayMs + 1);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading log chunk", e);
        }
    }
}
