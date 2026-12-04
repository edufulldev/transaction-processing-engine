package transaction_processing_engine.domain.exception;

import transaction_processing_engine.domain.enums.FailureType;

import java.util.Objects;

public class TransactionProcessingException extends DomainException{

    private final FailureType failureType;

    public TransactionProcessingException(
            FailureType failureType,
            String message
    ) {
        super(message);
        this.failureType = Objects.requireNonNull(failureType);
    }

    public TransactionProcessingException(
            FailureType failureType,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.failureType = Objects.requireNonNull(failureType);
    }
    public FailureType getFailureType() {
        return failureType;
    }
}
