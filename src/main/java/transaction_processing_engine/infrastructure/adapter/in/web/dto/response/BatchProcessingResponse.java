package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.model.BatchProcessingResult;

public record BatchProcessingResponse(

        int total,
        int processed,
        int success,
        int failed,
        int errors,
        long durationMs,
        double successRate,
        double throughput
) {

    public static BatchProcessingResponse fromDomain(BatchProcessingResult result) {
        return new BatchProcessingResponse(
                result.total(),
                result.processed(),
                result.success(),
                result.failed(),
                result.errors(),
                result.durationMs(),
                result.successRate(),
                result.throughput()
        );
    }
}
