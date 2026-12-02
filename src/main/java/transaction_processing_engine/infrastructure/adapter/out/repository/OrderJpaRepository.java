package transaction_processing_engine.infrastructure.adapter.out.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import transaction_processing_engine.infrastructure.adapter.out.entity.OrderEntity;

import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    Optional<OrderEntity> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);
}
