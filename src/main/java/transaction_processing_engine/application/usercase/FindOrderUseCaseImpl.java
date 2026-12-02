package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import transaction_processing_engine.domain.exception.OrderNotFoundException;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.port.in.FindOrderUseCase;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FindOrderUseCaseImpl implements FindOrderUseCase {

    private final OrderRepositoryPort orderRepository;

    @Override
    public Order findById(UUID id) {

        if (id == null) {
            throw new IllegalArgumentException("O identificador do pedido é obrigatório");
        }
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public Order findByExternalId(String externalId) {

        if (externalId == null || externalId.isBlank()) {

            throw new IllegalArgumentException("O identificador externo é obrigatório");
        }
        return orderRepository.findByExternalId(externalId)
                .orElseThrow(() -> new OrderNotFoundException(externalId));
    }
}
