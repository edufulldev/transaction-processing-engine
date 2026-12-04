package transaction_processing_engine.infrastructure.adapter.out.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TransactionEntity t WHERE t.id = :id")
    Optional<TransactionEntity> findByIdForUpdate(@Param("id")UUID id);

    List<TransactionEntity> findByOrderId(UUID orderId);

    Page<TransactionEntity> findByStatus(TransactionStatus status, Pageable pageable);

    long countByStatus(TransactionStatus status);
}
