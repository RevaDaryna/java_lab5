package ua.kpi.comsys.java;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import ua.kpi.comsys.polyglot.java.JavaServerLogRepository;
import ua.kpi.comsys.polyglot.java.LogAnalysisReport;
import ua.kpi.comsys.polyglot.kotlin.ExtensionsKt;
import ua.kpi.comsys.polyglot.kotlin.ServerTelemetryProcessor;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteropTest {

    private final JavaServerLogRepository fastRepository = new JavaServerLogRepository(0, 5);

    @Test
    void extensionFunctionIsCalledAsStaticMethod() {
        assertEquals("=== CLUSTER: EU-WEST-COMSYS ===", ExtensionsKt.clusterBadge(fastRepository));
    }

    @Test
    @Timeout(5)
    void defaultArgumentsAnalyzeChunksZeroToFive() throws Exception {
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository)) {
            LogAnalysisReport report = service.analyzeLogsAsync("srv-01").join();

            assertEquals("srv-01", report.serverId());
            assertEquals(3, report.totalErrors());
            assertEquals(4, report.totalWarnings());
        }
    }

    @Test
    @Timeout(5)
    void customRangeUsesAllArguments() throws Exception {
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository)) {
            LogAnalysisReport report = service.analyzeLogsAsync("srv-01", 3, 3).join();

            assertEquals(2, report.totalErrors());
            assertEquals(1, report.totalWarnings());
        }
    }

    @Test
    @Timeout(5)
    void unknownServerIsHandledAsEmptyLogs() throws Exception {
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository)) {
            LogAnalysisReport report = service.analyzeLogsAsync("srv-99").join();

            assertEquals(0, report.totalErrors());
            assertEquals(0, report.totalWarnings());
        }
    }

    @Test
    @Timeout(5)
    void missingChunksAreSkipped() throws Exception {
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository)) {
            LogAnalysisReport report = service.analyzeLogsAsync("srv-02", 0, 5).join();

            assertEquals(1, report.totalErrors());
            assertEquals(1, report.totalWarnings());
        }
    }

    @Test
    void invalidRangeThrowsIllegalArgumentException() throws Exception {
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository)) {
            assertThrows(IllegalArgumentException.class, () -> service.analyzeLogsAsync("srv-01", 3, 1));
        }
    }

    @Test
    void closedProcessorThrowsCheckedIOException() {
        ServerTelemetryProcessor service = ServerTelemetryProcessor.create(fastRepository);
        service.close();

        assertThrows(IOException.class, () -> service.analyzeLogsAsync("srv-01"));
    }

    @Test
    @Timeout(5)
    void chunksAreReadInParallel() throws Exception {
        JavaServerLogRepository slowRepository = new JavaServerLogRepository(200, 200);
        try (ServerTelemetryProcessor service = ServerTelemetryProcessor.create(slowRepository)) {
            LogAnalysisReport report = service.analyzeLogsAsync("srv-01").join();

            assertTrue(report.durationMs() < 600,
                    "6 chunks x 200 ms should run in parallel, was " + report.durationMs() + " ms");
        }
    }
}