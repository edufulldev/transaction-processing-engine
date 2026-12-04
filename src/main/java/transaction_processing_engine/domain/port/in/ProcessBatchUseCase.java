package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.model.BatchProcessingResult;

public interface ProcessBatchUseCase {

    BatchProcessingResult execute(int limit);
    BatchProcessingResult executeConcurrent(int limit);
}
