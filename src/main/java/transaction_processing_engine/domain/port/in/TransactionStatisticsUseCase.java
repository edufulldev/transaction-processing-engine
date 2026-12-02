package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.enums.TransactionStatus;

import java.util.Map;

public interface TransactionStatisticsUseCase {

    long countTotal();
    long countByStatus(TransactionStatus status);
    Map<TransactionStatus, Long> countGroupedByStatus();
}
