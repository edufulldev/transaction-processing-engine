package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import transaction_processing_engine.domain.model.BatchCreationResult;
import transaction_processing_engine.domain.port.in.CreateBatchOrdersUseCase;
import transaction_processing_engine.domain.port.in.CreateOrderUseCase;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateBatchOrdersUseCaseImpl
        implements CreateBatchOrdersUseCase {

    private static final int MAX_BATCH_SIZE = 1000;

    private final CreateOrderUseCase createOrderUseCase;

    @Override
    public BatchCreationResult execute(int quantity) {

        validateQuantity(quantity);

        long startTime = System.nanoTime();

        int created = 0;
        int errors = 0;

        String batchId = UUID.randomUUID().toString();

        log.info(
                "Cadastro em lote iniciado. batchId={}, quantity={}",
                batchId,
                quantity
        );

        for (int i = 1; i <= quantity; i++) {

            String externalId = "BATCH-" + batchId + "-" + i;

            BigDecimal amount = generateAmount();

            try {

                createOrderUseCase.execute(externalId, amount);

                created++;

            } catch (RuntimeException exception) {

                errors++;

                log.error(
                        "Erro ao cadastrar pedido. externalId={}",
                        externalId,
                        exception
                );
            }
        }

        long durationMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        BatchCreationResult result = new BatchCreationResult(
                quantity,
                created,
                errors,
                durationMs
        );

        log.info(
                "Cadastro em lote concluído. batchId={}, " +
                        "requested={}, created={}, errors={}, " +
                        "durationMs={}, throughput={}",
                batchId,
                quantity,
                created,
                errors,
                durationMs,
                result.throughput()
        );

        return result;
    }

    private BigDecimal generateAmount() {

        long cents = ThreadLocalRandom.current()
                .nextLong(1000, 1000001);

        return BigDecimal.valueOf(cents, 2);
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0 || quantity > MAX_BATCH_SIZE) {

            throw new IllegalArgumentException(
                    "A quantidade deve estar entre 1 e "
                            + MAX_BATCH_SIZE
            );
        }
    }
}