package transaction_processing_engine.domain.port.out;

import transaction_processing_engine.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {

    Order save(Order order);
    Optional<Order> findById(UUID id);
    Optional<Order> findByExternalId(String externalId);
    boolean existsByExternalId(String externalId);
    long count();
}
