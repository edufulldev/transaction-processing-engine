package transaction_processing_engine.infrastructure.adapter.out.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.exception.TransactionProcessingException;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.out.TransactionProcessorPort;
import transaction_processing_engine.infrastructure.config.TransactionSimulationProperties;

@Slf4j
@Component
@RequiredArgsConstructor
public class SimulatedTransactionProcessor implements TransactionProcessorPort {

    private final TransactionSimulationProperties properties;
    private final DeterministicFailureSimulator failureSimulator;

    @Override
    public void process(Transaction transaction, Order order) {

        if (!properties.isEnabled()) {
            return;
        }

        try {

            Thread.sleep(properties.getProcessingTimeMs());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new TransactionProcessingException(
                    FailureType.UNKNOWN_ERROR,
                    "Processamento interrompido",
                    e
            );
        }

        if (transaction.getAttemptCount() == 1) {

            failureSimulator.nextFailure().ifPresent(failureType -> {

                log.warn(
                        "Falha simulada. transactionId={}, failureType={}",
                        transaction.getId(),
                        failureType
                );

                throw new TransactionProcessingException(
                        failureType,
                        "Falha simulada: " + failureType.name()
                );
            });
        }

        log.debug(
                "Transação processada com sucesso: {}",
                transaction.getId()
        );
    }
}