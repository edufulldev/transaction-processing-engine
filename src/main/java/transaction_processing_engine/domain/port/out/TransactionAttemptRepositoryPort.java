package transaction_processing_engine.domain.port.out;

import transaction_processing_engine.domain.model.TransactionAttempt;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionAttemptRepositoryPort {

    TransactionAttempt save(TransactionAttempt attempt);

    Optional<TransactionAttempt> findById(UUID id);

    List<TransactionAttempt> findByTransactionId(UUID transactionId);

    long countByTransactionId(UUID transactionId);
}