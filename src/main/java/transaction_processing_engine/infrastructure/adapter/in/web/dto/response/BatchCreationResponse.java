package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.model.BatchCreationResult;

public record BatchCreationResponse(

        int requested,
        int created,
        int errors,
        long durationMs,
        double throughput
) {
    public static BatchCreationResponse fromDomain(BatchCreationResult result) {

        return new BatchCreationResponse(
                result.requested(),
                result.created(),
                result.errors(),
                result.durationMs(),
                result.throughput()
        );
    }
}
