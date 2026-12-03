package transaction_processing_engine.domain.model;

public record BatchCreationResult(
        int requested,
        int created,
        int errors,
        long durationMs
) {
    public double throughput() {

        if (durationMs <= 0) {
            return 0.0;
        }

        return (created * 1000.0) / durationMs;
    }
}
