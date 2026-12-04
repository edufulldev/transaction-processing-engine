package transaction_processing_engine.application.usercase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.model.BatchProcessingResult;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.ProcessBatchUseCase;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import transaction_processing_engine.domain.port.out.TransactionRepositoryPort;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ProcessBatchUseCaseImpl implements ProcessBatchUseCase {

    private static final int MAX_BATCH_SIZE = 1000;

    private final TransactionRepositoryPort transactionRepository;
    private final ProcessTransactionUseCase processTransactionUseCase;
    private final ExecutorService transactionExecutor;
    private final Semaphore semaphore;

    public ProcessBatchUseCaseImpl(
            TransactionRepositoryPort transactionRepository,
            ProcessTransactionUseCase processTransactionUseCase,
            @Qualifier("transactionExecutor")
            ExecutorService transactionExecutor,
            @Value("${transaction.processing.concurrency:10}")
            int concurrency) {

        if (concurrency <= 0) {
            throw new IllegalArgumentException(
                    "A concorrência deve ser maior que zero");
        }

        this.transactionRepository = transactionRepository;
        this.processTransactionUseCase = processTransactionUseCase;
        this.transactionExecutor = transactionExecutor;
        this.semaphore = new Semaphore(concurrency);
    }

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

        log.info("Processamento síncrono iniciado. total={}", total);

        for (Transaction transaction : transactions) {

            try {

                Transaction result =
                        processTransactionUseCase.execute(transaction.getId());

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

        return buildResult(
                "Síncrono",
                total,
                success,
                failed,
                errors,
                startTime
        );
    }

    @Override
    public BatchProcessingResult executeConcurrent(int limit) {

        validateLimit(limit);

        long startTime = System.nanoTime();

        List<Transaction> transactions =
                transactionRepository.findByStatus(
                        TransactionStatus.PENDING,
                        0,
                        limit
                );

        int total = transactions.size();

        log.info(
                "Processamento concorrente iniciado. total={}",
                total
        );

        List<CompletableFuture<TransactionStatus>> futures =
                transactions.stream()
                        .map(transaction ->
                                CompletableFuture.supplyAsync(
                                        () -> processConcurrentTransaction(transaction),
                                        transactionExecutor
                                )
                        )
                        .toList();

        int success = 0;
        int failed = 0;
        int errors = 0;

        for (CompletableFuture<TransactionStatus> future : futures) {

            TransactionStatus status = future.join();

            if (status == TransactionStatus.SUCCESS) {

                success++;

            } else if (status == TransactionStatus.FAILED
                    || status == TransactionStatus.DEAD_LETTER) {

                failed++;

            } else {

                errors++;
            }
        }

        return buildResult(
                "Concorrente",
                total,
                success,
                failed,
                errors,
                startTime
        );
    }

    private TransactionStatus processConcurrentTransaction(
            Transaction transaction) {

        boolean acquired = false;

        try {

            semaphore.acquire();

            acquired = true;

            Transaction result =
                    processTransactionUseCase.execute(
                            transaction.getId()
                    );

            return result.getStatus();

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            log.error(
                    "Processamento interrompido. transactionId={}",
                    transaction.getId(),
                    exception
            );

            return null;

        } catch (RuntimeException exception) {

            log.error(
                    "Erro no processamento concorrente. transactionId={}",
                    transaction.getId(),
                    exception
            );

            return null;

        } finally {

            if (acquired) {
                semaphore.release();
            }
        }
    }

    private BatchProcessingResult buildResult(
            String mode,
            int total,
            int success,
            int failed,
            int errors,
            long startTime) {

        long durationMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        int processed = success + failed;

        BatchProcessingResult result =
                new BatchProcessingResult(
                        total,
                        processed,
                        success,
                        failed,
                        errors,
                        durationMs
                );

        log.info(
                "Lote concluído. mode={}, total={}, processed={}, " +
                        "success={}, failed={}, errors={}, " +
                        "durationMs={}, throughput={}",
                mode,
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