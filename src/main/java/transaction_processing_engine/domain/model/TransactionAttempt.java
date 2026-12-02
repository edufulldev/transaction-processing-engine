package transaction_processing_engine.domain.model;

import transaction_processing_engine.domain.enums.AttemptStatus;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.exception.InvalidStatusTransitionException;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class TransactionAttempt {

    private final UUID id;
    private final UUID transactionId;
    private final int attemptNumber;

    private AttemptStatus status;
    private FailureType failureType;
    private String failureMessage;

    private final Instant startedAt;
    private Instant finishedAt;
    private Long durationMs;

    public TransactionAttempt(
            UUID transactionId,
            int attemptNumber
    ) {

        validateTransactionId(transactionId);
        validateAttemptNumber(attemptNumber);

        this.id = UUID.randomUUID();
        this.transactionId = transactionId;
        this.attemptNumber = attemptNumber;
        this.status = AttemptStatus.PROCESSING;
        this.startedAt = Instant.now();
    }

    private TransactionAttempt(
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

        validateTransactionId(transactionId);
        validateAttemptNumber(attemptNumber);
        validateDuration(durationMs);

        this.id = Objects.requireNonNull(id);
        this.transactionId = transactionId;
        this.attemptNumber = attemptNumber;
        this.status = Objects.requireNonNull(status);
        this.failureType = failureType;
        this.failureMessage = failureMessage;
        this.startedAt = Objects.requireNonNull(startedAt);
        this.finishedAt = finishedAt;
        this.durationMs = durationMs;
    }

    // Reconstituição do domínio

    public static TransactionAttempt restore(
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

        return new TransactionAttempt(
                id,
                transactionId,
                attemptNumber,
                status,
                failureType,
                failureMessage,
                startedAt,
                finishedAt,
                durationMs
        );
    }

    // Regras de negócio

    public void complete() {

        validateProcessing(AttemptStatus.SUCCESS);

        this.status = AttemptStatus.SUCCESS;

        clearFailure();
        finish();
    }

    public void fail(
            FailureType failureType,
            String failureMessage
    ) {

        validateProcessing(AttemptStatus.FAILED);
        validateFailure(failureType, failureMessage);

        this.status = AttemptStatus.FAILED;
        this.failureType = failureType;
        this.failureMessage = failureMessage;

        finish();
    }

    // Métodos auxiliares

    private void validateProcessing(
            AttemptStatus targetStatus
    ) {

        if (status != AttemptStatus.PROCESSING) {

            throw new InvalidStatusTransitionException(
                    status,
                    targetStatus
            );
        }
    }

    private void clearFailure() {

        this.failureType = null;
        this.failureMessage = null;
    }

    private void finish() {

        this.finishedAt = Instant.now();

        this.durationMs = Math.max(
                0L,
                Duration.between(
                        startedAt,
                        finishedAt
                ).toMillis()
        );
    }

    // Validações

    private static void validateTransactionId(
            UUID transactionId
    ) {

        if (transactionId == null) {

            throw new IllegalArgumentException(
                    "O identificador da transação é obrigatório"
            );
        }
    }

    private static void validateAttemptNumber(
            int attemptNumber
    ) {

        if (attemptNumber <= 0) {

            throw new IllegalArgumentException(
                    "O número da tentativa deve ser maior que zero"
            );
        }
    }

    private static void validateDuration(Long durationMs) {

        if (durationMs != null && durationMs < 0) {

            throw new IllegalArgumentException(
                    "A duração da tentativa não pode ser negativa"
            );
        }
    }

    private static void validateFailure(
            FailureType failureType,
            String failureMessage
    ) {

        Objects.requireNonNull(
                failureType,
                "O tipo da falha é obrigatório"
        );

        if (failureMessage == null || failureMessage.isBlank()) {

            throw new IllegalArgumentException(
                    "A descrição da falha é obrigatória"
            );
        }
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public FailureType getFailureType() {
        return failureType;
    }

    public String getFailureMessage() {
        return failureMessage;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    // Equals e HashCode

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof TransactionAttempt attempt)) {
            return false;
        }

        return id.equals(attempt.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}