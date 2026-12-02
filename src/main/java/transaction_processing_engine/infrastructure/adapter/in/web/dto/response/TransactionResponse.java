package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.Transaction;

import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(

        UUID id,
        UUID orderId,
        TransactionStatus status,
        FailureType failureType,
        String failureMessage,
        int attemptCount,
        int maxAttempts,
        Instant createdAt,
        Instant updatedAt,
        Instant startedAt,
        Instant finishedAt
) {
    public static TransactionResponse fromDomain(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getOrderId(),
                transaction.getStatus(),
                transaction.getFailureType(),
                transaction.getFailureMessage(),
                transaction.getAttemptCount(),
                transaction.getMaxAttempts(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt(),
                transaction.getStartedAt(),
                transaction.getFinishedAt()
        );
    }
}
