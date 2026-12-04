package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.BatchProcessingResult;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.ProcessBatchUseCase;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessBatchUseCaseImpl implements ProcessBatchUseCase {

    private static final int MAX_BATCH_SIZE = 1000;

    private final TransactionRepositoryPort transactionRepository;
    private final ProcessTransactionUseCase processTransactionUseCase;

    @Override
    public BatchProcessingResult execute(int limit) {

        validateLimit(limit);

        long startTime = System.nanoTime();

        List<Transaction> transactions =
                transactionRepository.findByStatus(
                        TransactionStatus.PENDING,
                        0,
                        limit
                );

        int total = transactions.size();
        int success = 0;
        int failed = 0;
        int errors = 0;

        log.info("Processamento em lote iniciado. total={}", total);

        for (Transaction transaction : transactions) {

            try {

                Transaction result =
                        processTransactionUseCase.execute(
                                transaction.getId()
                        );

                if (result.getStatus() == TransactionStatus.SUCCESS) {

                    success++;

                } else if (result.getStatus() == TransactionStatus.FAILED
                        || result.getStatus() == TransactionStatus.DEAD_LETTER) {
                    failed++;
                } else {

                    errors++;

                    log.warn(
                            "Status inesperado. transactionId={}, status={}",
                            result.getId(),
                            result.getStatus()
                    );
                }

            } catch (RuntimeException exception) {

                errors++;

                log.error(
                        "Erro no processamento. transactionId={}",
                        transaction.getId(),
                        exception
                );
            }
        }

        long durationMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        int processed = success + failed;

        BatchProcessingResult result = new BatchProcessingResult(
                total,
                processed,
                success,
                failed,
                errors,
                durationMs
        );

        log.info(
                "Lote concluído. total={}, processed={}, success={}, " +
                        "failed={}, errors={}, durationMs={}, throughput={}",
                total,
                processed,
                success,
                failed,
                errors,
                durationMs,
                result.throughput()
        );

        return result;
    }

    private void validateLimit(int limit) {

        if (limit <= 0 || limit > MAX_BATCH_SIZE) {

            throw new IllegalArgumentException(
                    "O limite deve estar entre 1 e " + MAX_BATCH_SIZE
            );
        }
    }
}