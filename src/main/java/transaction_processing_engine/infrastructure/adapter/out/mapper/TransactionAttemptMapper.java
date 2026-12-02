package transaction_processing_engine.infrastructure.adapter.out.mapper;

import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.model.TransactionAttempt;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionAttemptEntity;

@Component
public class TransactionAttemptMapper {

    public TransactionAttemptEntity toEntity(TransactionAttempt attempt) {

        return TransactionAttemptEntity.builder()
                .id(attempt.getId())
                .transactionId(attempt.getTransactionId())
                .attemptNumber(attempt.getAttemptNumber())
                .status(attempt.getStatus())
                .failureType(attempt.getFailureType())
                .failureMessage(attempt.getFailureMessage())
                .startedAt(attempt.getStartedAt())
                .finishedAt(attempt.getFinishedAt())
                .durationMs(attempt.getDurationMs())
                .build();
    }
    public TransactionAttempt toDomain(TransactionAttemptEntity entity) {

        return TransactionAttempt.restore(
                entity.getId(),
                entity.getTransactionId(),
                entity.getAttemptNumber(),
                entity.getStatus(),
                entity.getFailureType(),
                entity.getFailureMessage(),
                entity.getStartedAt(),
                entity.getFinishedAt(),
                entity.getDurationMs()
        );
    }
}
