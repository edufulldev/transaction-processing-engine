package transaction_processing_engine.domain.exception;

import java.util.UUID;

public class TransactionNotFoundException extends DomainException{

    public TransactionNotFoundException(UUID id) {

        super("Transação não encontrada: " + id);
    }
}
