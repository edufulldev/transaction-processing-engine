package transaction_processing_engine.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import transaction_processing_engine.domain.model.TransactionAttempt;
import transaction_processing_engine.domain.port.out.TransactionAttemptRepositoryPort;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionAttemptEntity;
import transaction_processing_engine.infrastructure.adapter.out.mapper.TransactionAttemptMapper;
import transaction_processing_engine.infrastructure.adapter.out.repository.TransactionAttemptJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TransactionAttemptPersistenceAdapter
        implements TransactionAttemptRepositoryPort {

    private final TransactionAttemptJpaRepository repository;
    private final TransactionAttemptMapper mapper;

    @Override
    public TransactionAttempt save(TransactionAttempt attempt) {

        TransactionAttemptEntity entity = mapper.toEntity(attempt);

        TransactionAttemptEntity savedEntity = repository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<TransactionAttempt> findById(UUID id) {

        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<TransactionAttempt> findByTransactionId(UUID transactionId) {

        return repository
                .findByTransactionIdOrderByAttemptNumberAsc(transactionId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countByTransactionId(UUID transactionId) {

        return repository.countByTransactionId(transactionId);
    }
}