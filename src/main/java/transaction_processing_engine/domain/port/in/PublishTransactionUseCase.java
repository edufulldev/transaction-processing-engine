package transaction_processing_engine.domain.port.in;

import java.util.UUID;

public interface PublishTransactionUseCase {

    void execute(UUID transactionId);
}
