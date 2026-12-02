package transaction_processing_engine.domain.exception;

import java.util.UUID;

public class MaxAttemptsExceededException extends DomainException {

    public MaxAttemptsExceededException(
            UUID transactionId,
            int maxAttempts) {

        super(String.format(
                "A transação %s atingiu o limite de %d tentativas",
                transactionId,
                maxAttempts
        ));
    }
}