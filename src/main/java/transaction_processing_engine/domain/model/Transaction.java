package transaction_processing_engine.domain.model;

import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.exception.DomainException;
import transaction_processing_engine.domain.exception.InvalidStatusTransitionException;
import transaction_processing_engine.domain.exception.MaxAttemptsExceededException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Transaction {

    private final UUID id;
    private final UUID orderId;

    private TransactionStatus status;
    private FailureType failureType;
    private String failureMessage;

    private int attemptCount;
    private final int maxAttempts;

    private final Instant createdAt;
    private Instant updatedAt;
    private Instant startedAt;
    private Instant finishedAt;

    public Transaction(UUID orderId, int maxAttempts) {

        validateOrderId(orderId);
        validateMaxAttempts(maxAttempts);

        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.status = TransactionStatus.PENDING;
        this.attemptCount = 0;
        this.maxAttempts = maxAttempts;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    private Transaction(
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

        validateOrderId(orderId);
        validateMaxAttempts(maxAttempts);
        validateAttemptCount(attemptCount, maxAttempts);

        this.id = Objects.requireNonNull(id);
        this.orderId = orderId;
        this.status = Objects.requireNonNull(status);
        this.failureType = failureType;
        this.failureMessage = failureMessage;
        this.attemptCount = attemptCount;
        this.maxAttempts = maxAttempts;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    // Reconstituição do domínio

    public static Transaction restore(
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

        return new Transaction(
                id,
                orderId,
                status,
                failureType,
                failureMessage,
                attemptCount,
                maxAttempts,
                createdAt,
                updatedAt,
                startedAt,
                finishedAt
        );
    }

    // Regras de negócio

    public void startProcessing() {

        validateTransition(
                TransactionStatus.PROCESSING,
                TransactionStatus.PENDING,
                TransactionStatus.RETRYING
        );

        validateAttemptLimit();

        Instant now = Instant.now();

        this.status = TransactionStatus.PROCESSING;
        this.attemptCount++;
        this.startedAt = now;
        this.updatedAt = now;
        this.finishedAt = null;

        clearFailure();
    }

    public void complete() {

        validateTransition(
                TransactionStatus.SUCCESS,
                TransactionStatus.PROCESSING
        );

        this.status = TransactionStatus.SUCCESS;

        clearFailure();
        finishProcessing();
    }

    public void fail(
            FailureType failureType,
            String failureMessage
    ) {

        validateTransition(
                TransactionStatus.FAILED,
                TransactionStatus.PROCESSING
        );

        validateFailure(failureType, failureMessage);

        this.status = TransactionStatus.FAILED;
        this.failureType = failureType;
        this.failureMessage = failureMessage;

        finishProcessing();
    }

    public boolean canRetry() {

        if (status != TransactionStatus.FAILED
                || attemptCount >= maxAttempts
                || failureType == null) {

            return false;
        }

        return switch (failureType) {

            case EXTERNAL_SERVICE_UNAVAILABLE -> true;

            case TIMEOUT,
                 DATABASE_ERROR,
                 VALIDATION_ERROR,
                 DUPLICATE_TRANSACTION,
                 BUSINESS_RULE_VIOLATION,
                 UNKNOWN_ERROR -> false;
        };
    }

    public void scheduleRetry() {

        validateTransition(
                TransactionStatus.RETRYING,
                TransactionStatus.FAILED
        );

        validateAttemptLimit();

        if (!canRetry()) {
            throw new DomainException(
                    "A falha não permite reprocessamento automático"
            );
        }

        this.status = TransactionStatus.RETRYING;
        this.updatedAt = Instant.now();
    }

    public void moveToDeadLetter() {

        validateTransition(
                TransactionStatus.DEAD_LETTER,
                TransactionStatus.FAILED
        );

        if (canRetry()) {
            throw new DomainException(
                    "A transação ainda permite reprocessamento"
            );
        }

        this.status = TransactionStatus.DEAD_LETTER;
        this.updatedAt = Instant.now();
    }

    public void cancel() {

        validateTransition(
                TransactionStatus.CANCELLED,
                TransactionStatus.PENDING
        );

        this.status = TransactionStatus.CANCELLED;

        finishProcessing();
    }

    // Métodos auxiliares

    private void validateTransition(
            TransactionStatus targetStatus,
            TransactionStatus... allowedStatuses
    ) {

        for (TransactionStatus allowedStatus : allowedStatuses) {

            if (this.status == allowedStatus) {
                return;
            }
        }

        throw new InvalidStatusTransitionException(
                this.status,
                targetStatus
        );
    }

    private void validateAttemptLimit() {

        if (attemptCount >= maxAttempts) {
            throw new MaxAttemptsExceededException(
                    id,
                    maxAttempts
            );
        }
    }

    private void clearFailure() {
        this.failureType = null;
        this.failureMessage = null;
    }

    private void finishProcessing() {

        Instant now = Instant.now();

        this.finishedAt = now;
        this.updatedAt = now;
    }

    // Validações

    private static void validateOrderId(UUID orderId) {

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "O identificador do pedido é obrigatório"
            );
        }
    }

    private static void validateMaxAttempts(int maxAttempts) {

        if (maxAttempts <= 0) {
            throw new IllegalArgumentException(
                    "O número máximo de tentativas deve ser maior que zero"
            );
        }
    }

    private static void validateAttemptCount(
            int attemptCount,
            int maxAttempts
    ) {

        if (attemptCount < 0 || attemptCount > maxAttempts) {
            throw new IllegalArgumentException(
                    "Quantidade de tentativas inválida"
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

    public UUID getOrderId() {
        return orderId;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public FailureType getFailureType() {
        return failureType;
    }

    public String getFailureMessage() {
        return failureMessage;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    // Equals e HashCode

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Transaction transaction)) {
            return false;
        }

        return id.equals(transaction.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}