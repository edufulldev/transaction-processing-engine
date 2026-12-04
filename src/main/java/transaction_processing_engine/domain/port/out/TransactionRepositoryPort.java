package transaction_processing_engine.domain.port.out;

import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepositoryPort {

    Transaction save(Transaction transaction);
    Optional<Transaction> findById(UUID id);
    Optional<Transaction> findByIdForUpdate(UUID id);
    List<Transaction> findByOrderId(UUID orderId);
    List<Transaction> findByStatus(TransactionStatus status, int offset, int limit);
    long countByStatus(TransactionStatus status);
    long count();
}
