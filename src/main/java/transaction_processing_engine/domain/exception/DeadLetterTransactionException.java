package transaction_processing_engine.domain.exception;

import java.util.UUID;

public class DeadLetterTransactionException extends DomainException{

    public DeadLetterTransactionException(UUID transactionId, String failureMessage) {
        super(
                "Transação encaminhada para Dead Letter: "
                        + transactionId
                        + " - "
                        + failureMessage
        );
    }
}
