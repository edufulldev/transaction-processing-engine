package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.enums.TransactionStatus;

import java.util.Map;

public record TransactionStatisticsResponse(

        long total,
        long success,
        long failed,
        long pending,
        long processing,
        long retrying,
        long deadLetter,
        long cancelled,
        double successRate
) {
    public static TransactionStatisticsResponse from(Map<TransactionStatus, Long> statistics) {

        long total = statistics.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        long success = statistics.getOrDefault(
                TransactionStatus.SUCCESS, 0L);

        double successRate = total == 0
                ? 0.0
                : (success * 100.0) / total;

        return new TransactionStatisticsResponse(
                total,
                success,
                statistics.getOrDefault(TransactionStatus.FAILED, 0L),
                statistics.getOrDefault(TransactionStatus.PENDING, 0L),
                statistics.getOrDefault(TransactionStatus.PROCESSING, 0L),
                statistics.getOrDefault(TransactionStatus.RETRYING, 0L),
                statistics.getOrDefault(TransactionStatus.DEAD_LETTER, 0L),
                statistics.getOrDefault(TransactionStatus.CANCELLED, 0L),
                successRate
        );
    }
}
