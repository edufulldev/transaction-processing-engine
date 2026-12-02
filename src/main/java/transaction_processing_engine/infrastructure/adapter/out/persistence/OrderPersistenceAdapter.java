package transaction_processing_engine.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.port.out.OrderRepositoryPort;
import transaction_processing_engine.infrastructure.adapter.out.entity.OrderEntity;
import transaction_processing_engine.infrastructure.adapter.out.mapper.OrderMapper;
import transaction_processing_engine.infrastructure.adapter.out.repository.OrderJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository repository;
    private final OrderMapper mapper;

    @Override
    public Order save(Order order) {
        OrderEntity entity = mapper.toEntity(order);
        OrderEntity savedEntity = repository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(UUID id) {

        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Order> findByExternalId(String externalId) {

        return repository.findByExternalId(externalId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByExternalId(String externalId) {

        return repository.existsByExternalId(externalId);
    }

    @Override
    public long count() {

        return repository.count();
    }
}
