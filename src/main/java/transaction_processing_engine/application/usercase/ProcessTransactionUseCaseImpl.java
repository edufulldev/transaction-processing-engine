package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import transaction_processing_engine.application.service.TransactionProcessingService;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.exception.OrderNotFoundException;
import transaction_processing_engine.domain.exception.TransactionNotFoundException;
import transaction_processing_engine.domain.exception.TransactionProcessingException;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.model.TransactionAttempt;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionProcessorPort;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessTransactionUseCaseImpl implements ProcessTransactionUseCase {

    private final TransactionProcessingService processingService;
    private final TransactionProcessorPort transactionProcessor;
    private final TransactionRepositoryPort transactionRepository;
    private final OrderRepositoryPort orderRepository;

    @Override
    public Transaction execute(UUID transactionId) {

        if (transactionId == null) {
            throw new IllegalArgumentException(
                    "O identificador da transação é obrigatório"
            );
        }

        TransactionAttempt attempt =
                processingService.startProcessing(transactionId);

        Transaction transaction = transactionRepository
                .findById(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(transactionId)
                );

        Order order = orderRepository
                .findById(transaction.getOrderId())
                .orElseThrow(() ->
                        new OrderNotFoundException(transaction.getOrderId())
                );

        try {

            transactionProcessor.process(transaction, order);

        } catch (TransactionProcessingException exception) {

            log.warn(
                    "Falha no processamento. transactionId={}, failureType={}",
                    transactionId,
                    exception.getFailureType()
            );

            return processingService.failProcessing(
                    transactionId,
                    attempt.getId(),
                    exception.getFailureType(),
                    exception.getMessage()
            );

        } catch (RuntimeException exception) {

            log.error(
                    "Erro durante o processamento. transactionId={}",
                    transactionId,
                    exception
            );

            return processingService.failProcessing(
                    transactionId,
                    attempt.getId(),
                    FailureType.UNKNOWN_ERROR,
                    "Falha durante a execução do processador"
            );
        }

        return processingService.completeProcessing(
                transactionId,
                attempt.getId()
        );
    }
}