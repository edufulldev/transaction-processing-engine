package transaction_processing_engine.infrastructure.adapter.out.mapper;

import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionEntity;

@Component
public class TransactionMapper {

    public TransactionEntity toEntity(Transaction transaction) {

        return TransactionEntity.builder()
                .id(transaction.getId())
                .orderId(transaction.getOrderId())
                .status(transaction.getStatus())
                .failureType(transaction.getFailureType())
                .failureMessage(transaction.getFailureMessage())
                .attemptCount(transaction.getAttemptCount())
                .maxAttempts(transaction.getMaxAttempts())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .startedAt(transaction.getStartedAt())
                .finishedAt(transaction.getFinishedAt())
                .build();
    }
    public Transaction toDomain(TransactionEntity entity) {

        return Transaction.restore(
                entity.getId(),
                entity.getOrderId(),
                entity.getStatus(),
                entity.getFailureType(),
                entity.getFailureMessage(),
                entity.getAttemptCount(),
                entity.getMaxAttempts(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getStartedAt(),
                entity.getFinishedAt()
        );
    }
}
