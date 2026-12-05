package transaction_processing_engine.domain.port.out;

import java.util.UUID;

public interface TransactionPublisherPort {
    void publish(UUID transactionId);
}
