package transaction_processing_engine.infrastructure.adapter.out.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionAttemptEntity;

import java.util.List;
import java.util.UUID;

public interface TransactionAttemptJpaRepository extends JpaRepository<TransactionAttemptEntity, UUID> {


    List<TransactionAttemptEntity>
    findByTransactionIdOrderByAttemptNumberAsc(UUID transactionId);

    long countByTransactionId(UUID transactionId);
}
