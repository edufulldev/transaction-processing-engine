package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.model.Transaction;

import java.util.UUID;

public interface RetryTransactionUseCase {

    Transaction execute(UUID transactionId);
}
