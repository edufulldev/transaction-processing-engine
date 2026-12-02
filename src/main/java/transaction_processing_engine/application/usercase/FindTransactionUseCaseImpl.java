package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.exception.OrderNotFoundException;
import transaction_processing_engine.domain.exception.TransactionNotFoundException;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.model.TransactionAttempt;
import transaction_processing_engine.domain.port.in.FindTransactionUseCase;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionAttemptRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FindTransactionUseCaseImpl implements FindTransactionUseCase {

    private final TransactionRepositoryPort transactionRepository;
    private final TransactionAttemptRepositoryPort attemptRepository;
    private final OrderRepositoryPort orderRepository;

    @Override
    public Transaction findById(UUID id) {

        validateId(id, "O identificador da transação é obrigatório");

        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    public List<Transaction> findByOrderId(UUID orderId) {

        validateId(orderId, "O identificador do pedido é obrigatório");

        orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return transactionRepository.findByOrderId(orderId);
    }

    @Override
    public List<Transaction> findByStatus(
            TransactionStatus status,
            int offset,
            int limit
    ) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "O status da transação é obrigatório"
            );
        }

        if (offset < 0) {
            throw new IllegalArgumentException(
                    "O offset não pode ser negativo"
            );
        }

        if (limit <= 0 || limit > 1000) {
            throw new IllegalArgumentException(
                    "O limite deve estar entre 1 e 1000"
            );
        }

        return transactionRepository.findByStatus(
                status,
                offset,
                limit
        );
    }

    @Override
    public List<TransactionAttempt> findAttempts(UUID transactionId) {

        findById(transactionId);

        return attemptRepository.findByTransactionId(transactionId);
    }

    private void validateId(UUID id, String message) {

        if (id == null) {
            throw new IllegalArgumentException(message);
        }
    }
}