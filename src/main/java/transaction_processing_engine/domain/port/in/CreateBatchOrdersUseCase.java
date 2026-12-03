package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.model.BatchCreationResult;

public interface CreateBatchOrdersUseCase {

    BatchCreationResult execute(int quantity);
}
