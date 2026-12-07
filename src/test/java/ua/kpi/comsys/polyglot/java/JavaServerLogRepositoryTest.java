package ua.kpi.comsys.polyglot.java;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JavaServerLogRepositoryTest {

    private final JavaServerLogRepository repository = new JavaServerLogRepository(0, 0);

    @Test
    void returnsKnownChunk() {
        String chunk = repository.fetchLogChunk("srv-01", 1);

        assertNotNull(chunk);
        assertTrue(chunk.contains("ERROR"));
    }

    @Test
    void returnsNullForUnknownServer() {
        assertNull(repository.fetchLogChunk("srv-99", 0));
    }

    @Test
    void returnsNullForChunkOutOfRange() {
        assertNull(repository.fetchLogChunk("srv-02", 2));
        assertNull(repository.fetchLogChunk("srv-01", -1));
    }

    @Test
    void returnsClusterRegion() {
        assertEquals("EU-WEST-COMSYS", repository.getClusterRegion());
    }

    @Test
    void rejectsInvalidDelayRange() {
        assertThrows(IllegalArgumentException.class, () -> new JavaServerLogRepository(-1, 10));
        assertThrows(IllegalArgumentException.class, () -> new JavaServerLogRepository(20, 10));
    }
}