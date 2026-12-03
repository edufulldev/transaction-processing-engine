package transaction_processing_engine.domain.port.out;

import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;

public interface TransactionProcessorPort {

    void process(Transaction transaction, Order order);
}
