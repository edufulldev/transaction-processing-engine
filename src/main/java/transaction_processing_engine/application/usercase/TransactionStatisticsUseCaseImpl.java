package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.port.in.TransactionStatisticsUseCase;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionStatisticsUseCaseImpl implements TransactionStatisticsUseCase {

    private final TransactionRepositoryPort transactionRepository;

    @Override
    public long countTotal() {
        return transactionRepository.count();
    }

    @Override
    public long countByStatus(TransactionStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "O status da transação é obrigatório"
            );
        }

        return transactionRepository.countByStatus(status);
    }

    @Override
    public Map<TransactionStatus, Long> countGroupedByStatus() {

        Map<TransactionStatus, Long> statistics =
                new EnumMap<>(TransactionStatus.class);

        for (TransactionStatus status : TransactionStatus.values()) {

            long count = transactionRepository.countByStatus(status);

            statistics.put(status, count);
        }

        return statistics;
    }
}