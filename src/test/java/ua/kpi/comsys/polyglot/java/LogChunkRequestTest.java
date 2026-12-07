package ua.kpi.comsys.polyglot.java;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LogChunkRequestTest {

    @Test
    void createsValidRequest() {
        LogChunkRequest request = new LogChunkRequest("srv-01", 0, 5);

        assertEquals("srv-01", request.serverId());
        assertEquals(0, request.startChunk());
        assertEquals(5, request.endChunk());
    }

    @Test
    void allowsSingleChunkRange() {
        LogChunkRequest request = new LogChunkRequest("srv-01", 3, 3);

        assertEquals(3, request.startChunk());
        assertEquals(3, request.endChunk());
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void rejectsNullServerId() {
        assertThrows(NullPointerException.class, () -> new LogChunkRequest(null, 0, 5));
    }

    @Test
    void rejectsNegativeStartChunk() {
        assertThrows(IllegalArgumentException.class, () -> new LogChunkRequest("srv-01", -1, 5));
    }

    @Test
    void rejectsEndBeforeStart() {
        assertThrows(IllegalArgumentException.class, () -> new LogChunkRequest("srv-01", 4, 2));
    }
}