package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.model.TransactionAttempt;

import java.util.List;
import java.util.UUID;

public interface FindTransactionUseCase {

    Transaction findById(UUID id);

    List<Transaction> findByOrderId(UUID orderId);

    List<Transaction> findByStatus(
            TransactionStatus status,
            int offset,
            int limit
    );

    List<TransactionAttempt> findAttempts(UUID transactionId);
}