package transaction_processing_engine.infrastructure.adapter.out.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.out.TransactionProcessorPort;

@Slf4j
@Component
public class SimulatedTransactionProcessor implements TransactionProcessorPort {

    private static final long PROCESSING_TIME_MS = 100L;

    @Override
    public void process(Transaction transaction, Order order) {

        log.debug(
                "Iniciando processamento. transactionId={}, orderId={}",
                transaction.getId(), order.getId());
        try {
            Thread.sleep(PROCESSING_TIME_MS);
        }catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalArgumentException("Processamento da transação interrompido",
                    exception);
        }
        log.debug(
                "Processamento concluído. transactionId={}",
                transaction.getId()
        );
    }
}
