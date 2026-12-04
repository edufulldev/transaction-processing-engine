package transaction_processing_engine.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.domain.exception.DomainException;
import transaction_processing_engine.domain.exception.OrderNotFoundException;
import transaction_processing_engine.domain.exception.TransactionNotFoundException;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.model.TransactionAttempt;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionAttemptRepositoryPort;
import transaction_processing_engine.domain.enums.OrderStatus;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionProcessingService {

    private final OrderRepositoryPort orderRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final TransactionAttemptRepositoryPort attemptRepository;

    @Transactional
    public TransactionAttempt startProcessing(UUID transactionId) {

        Transaction transaction = findTransaction(transactionId);

        Order order = findOrder(transaction.getOrderId());

        transaction.startProcessing();

        if (order.getStatus() == OrderStatus.PENDING) {

            order.startProcessing();

        } else if (order.getStatus() != OrderStatus.PROCESSING) {

            throw new IllegalStateException(
                    "O pedido não está apto para processamento: "
                            + order.getStatus()
            );
        }

        TransactionAttempt attempt = new TransactionAttempt(
                transaction.getId(),
                transaction.getAttemptCount()
        );

        orderRepository.save(order);

        transactionRepository.save(transaction);

        TransactionAttempt savedAttempt =
                attemptRepository.save(attempt);

        log.info(
                "Processamento iniciado. transactionId={}, attemptNumber={}",
                transaction.getId(),
                transaction.getAttemptCount()
        );

        return savedAttempt;
    }

    @Transactional
    public Transaction completeProcessing(UUID transactionId, UUID attemptId) {

        Transaction transaction = findTransaction(transactionId);
        Order order = findOrder(transaction.getOrderId());

        TransactionAttempt attempt = findAttempt(transactionId, attemptId);

        transaction.complete();
        attempt.complete();
        order.complete();

        attemptRepository.save(attempt);
        orderRepository.save(order);

        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info(
                "Processamento concluído. transactionId={}, attemptNumber={}, durationMs={}",
                transactionId,
                attempt.getAttemptNumber(),
                attempt.getDurationMs()
        );

        return savedTransaction;
    }
    @Transactional
    public Transaction failProcessing(
            UUID transactionId,
            UUID attemptId,
            FailureType failureType,
            String failureMessage
    ) {

        Transaction transaction = findTransaction(transactionId);

        Order order = findOrder(transaction.getOrderId());

        TransactionAttempt attempt = findAttempt(
                transactionId,
                attemptId
        );

        transaction.fail(failureType, failureMessage);

        attempt.fail(failureType, failureMessage);

        if (!transaction.canRetry()) {

            transaction.moveToDeadLetter();
            order.fail();

            orderRepository.save(order);

            log.warn(
                    "Transação encaminhada para DEAD_LETTER. " +
                            "transactionId={}, failureType={}, attemptCount={}",
                    transactionId,
                    failureType,
                    transaction.getAttemptCount()
            );
        }

        attemptRepository.save(attempt);

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        log.warn(
                "Falha no processamento. transactionId={}, attemptNumber={}, failureType={}, durationMs={}, retryable={}",
                transactionId,
                attempt.getAttemptNumber(),
                failureType,
                attempt.getDurationMs(),
                transaction.canRetry()
        );

        return savedTransaction;
    }

    @Transactional
    public void scheduleRetry(UUID transactionId) {

        Transaction transaction = findTransaction(transactionId);
        transaction.scheduleRetry();
        transactionRepository.save(transaction);

        log.info(
                "Reprocessamento agendado. transactionId={}, attemptCount={}",
                transactionId, transaction.getAttemptCount());
    }

    private Transaction findTransaction(UUID transactionId) {

        return transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(transactionId)
                );
    }

    private Order findOrder(UUID orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderId)
                );
    }
    private TransactionAttempt findAttempt(UUID transactionId, UUID attemptId) {

        TransactionAttempt attempt = attemptRepository
                .findById(attemptId)
                .orElseThrow(() -> new DomainException("Tentativa não encontrada: " + attemptId));

        if (!attempt.getTransactionId().equals(transactionId)) {
            throw new DomainException("A tentativa não pertence à transação informada");
        }

        return attempt;
    }

}