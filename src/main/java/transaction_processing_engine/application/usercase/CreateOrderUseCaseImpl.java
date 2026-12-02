package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import transaction_processing_engine.domain.exception.DuplicateOrderException;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.CreateOrderUseCase;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CreateOrderUseCaseImpl implements CreateOrderUseCase {

    private static final int DEFAULT_MAX_ATTEMPTS = 3;

    private final OrderRepositoryPort orderRepository;
    private final TransactionRepositoryPort transactionRepository;

    @Override
    @Transactional
    public Order execute(String externalId, BigDecimal amount) {

        Order order = new Order(externalId, amount);

        if(orderRepository.existsByExternalId(externalId)) {

            throw new DuplicateOrderException(externalId);
        }
        Order savedOrder = orderRepository.save(order);

        Transaction transaction = new Transaction(savedOrder.getId(), DEFAULT_MAX_ATTEMPTS);

        transactionRepository.save(transaction);

        return savedOrder;
    }
}
