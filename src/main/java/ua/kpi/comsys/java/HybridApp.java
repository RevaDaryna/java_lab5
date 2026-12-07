package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.JavaServerLogRepository;
import ua.kpi.comsys.polyglot.java.LogAnalysisReport;
import ua.kpi.comsys.polyglot.kotlin.ExtensionsKt;
import ua.kpi.comsys.polyglot.kotlin.ServerTelemetryProcessor;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class HybridApp {

    public static void main(String[] args) {
        System.out.println("=== Java 25 - Kotlin Polyglot Interop Application ===");

        var repo = new JavaServerLogRepository();

        String badge = ExtensionsKt.clusterBadge(repo);
        System.out.println("Extension Result: " + badge);

        try (var service = ServerTelemetryProcessor.create(repo)) {
            CompletableFuture<LogAnalysisReport> future = service.analyzeLogsAsync("srv-01");
            var result = future.join();
            System.out.println("Processed result: " + result);

            var customRange = service.analyzeLogsAsync("srv-02", 0, 1).join();
            System.out.println("Custom range result: " + customRange);
        } catch (IOException e) {
            System.err.println("Telemetry processor is unavailable: " + e.getMessage());
        }
    }
}