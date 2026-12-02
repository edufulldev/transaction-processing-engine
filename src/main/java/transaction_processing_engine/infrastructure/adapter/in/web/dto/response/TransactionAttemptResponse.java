package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.enums.AttemptStatus;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.model.TransactionAttempt;

import java.time.Instant;
import java.util.UUID;

public record TransactionAttemptResponse(

        UUID id,
        UUID transactionId,
        int attemptNumber,
        AttemptStatus status,
        FailureType failureType,
        String failureMessage,
        Instant startedAt,
        Instant finishedAt,
        Long durationMs
) {
    public static TransactionAttemptResponse fromDomain(TransactionAttempt attempt) {

        return new TransactionAttemptResponse(
                attempt.getId(),
                attempt.getTransactionId(),
                attempt.getAttemptNumber(),
                attempt.getStatus(),
                attempt.getFailureType(),
                attempt.getFailureMessage(),
                attempt.getStartedAt(),
                attempt.getFinishedAt(),
                attempt.getDurationMs()
        );
    }
}
