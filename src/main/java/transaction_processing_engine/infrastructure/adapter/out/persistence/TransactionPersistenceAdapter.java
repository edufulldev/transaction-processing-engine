package transaction_processing_engine.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;
import transaction_processing_engine.infrastructure.adapter.out.entity.TransactionEntity;
import transaction_processing_engine.infrastructure.adapter.out.mapper.TransactionMapper;
import transaction_processing_engine.infrastructure.adapter.out.repository.TransactionJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TransactionPersistenceAdapter implements TransactionRepositoryPort {

    private final TransactionJpaRepository repository;
    private final TransactionMapper mapper;

    @Override
    public Optional<Transaction> findByIdForUpdate(UUID id) {

        return repository.findByIdForUpdate(id)
                .map(mapper::toDomain);
    }

    @Override
    public Transaction save(Transaction transaction) {

        TransactionEntity entity = mapper.toEntity(transaction);
        TransactionEntity savedEntity = repository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Transaction> findById(UUID id) {

        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Transaction> findByOrderId(UUID orderId) {

        return repository.findByOrderId(orderId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findByStatus(TransactionStatus status, int offset, int limit) {

        validatePagination(offset, limit);

        int page = offset / limit;
        int remainder = offset % limit;

        Sort sort = Sort.by(
                Sort.Order.asc("createdAt"),
                Sort.Order.asc("id")
        );

        Pageable pageable = PageRequest.of(
                page,
                limit,
                sort
        );
        List<TransactionEntity> entities =
                repository.findByStatus(status, pageable).getContent();

        if (remainder == 0) {

            return entities.stream()
                    .map(mapper::toDomain)
                    .toList();
        }

        List<TransactionEntity> nextEntities =
                repository.findByStatus(status, pageable.next()).getContent();

        return java.util.stream.Stream.concat(entities.stream().skip(remainder), nextEntities.stream())
                .limit(limit)
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countByStatus(TransactionStatus status) {

        return repository.countByStatus(status);
    }

    @Override
    public long count() {

        return repository.count();
    }

    private void validatePagination(int offset, int limit) {

        if (offset < 0){
            throw new IllegalArgumentException( "O offset não pode ser negativo");
        }
        if (limit <= 0 || limit > 1000) {
            throw new IllegalArgumentException("O limite deve estar entre 1 e 1000");
        }
    }
}
