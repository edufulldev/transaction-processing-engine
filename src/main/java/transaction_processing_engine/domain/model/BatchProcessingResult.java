package transaction_processing_engine.domain.model;

public record BatchProcessingResult(

        int total,
        int processed,
        int success,
        int failed,
        int errors,
        long durationMs
) {
    public double successRate() {

        if (total == 0) {
            return 0.0;
        }

        return (success * 100.0) / total;
    }
    public double throughput() {

        if (durationMs <= 0) {
            return 0.0;
        }

        return (processed * 1000.0) / durationMs;
    }
}
