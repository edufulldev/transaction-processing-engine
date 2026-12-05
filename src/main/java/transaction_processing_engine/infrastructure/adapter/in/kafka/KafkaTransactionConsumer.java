package transaction_processing_engine.infrastructure.adapter.in.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.exception.DeadLetterTransactionException;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.FindTransactionUseCase;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import transaction_processing_engine.domain.port.in.RetryTransactionUseCase;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaTransactionConsumer {

    private final ProcessTransactionUseCase processTransactionUseCase;
    private final FindTransactionUseCase findTransactionUseCase;
    private final RetryTransactionUseCase retryTransactionUseCase;

    @KafkaListener(topics = "${transaction.kafka.topic}")
    public void consume(ConsumerRecord<String, String> record) {

        UUID transactionId = UUID.fromString(record.value());

        log.info(
                "Mensagem recebida. transactionId={}, partition={}, offset={}",
                transactionId,
                record.partition(),
                record.offset()
        );

        Transaction transaction =
                findTransactionUseCase.findById(transactionId);

        Transaction result;

        switch (transaction.getStatus()) {

            case PENDING, RETRYING ->
                    result = processTransactionUseCase.execute(transactionId);

            case FAILED, DEAD_LETTER ->
                    result = transaction;

            case PROCESSING -> throw new IllegalStateException(
                    "Transação em processamento. Necessária verificação: "
                            + transactionId
            );

            default -> {
                log.info(
                        "Transação ignorada. transactionId={}, status={}",
                        transactionId,
                        transaction.getStatus()
                );

                return;
            }
        }

        while (result.canRetry()) {

            log.warn(
                    "Executando retry automático. transactionId={}, attempt={}, maxAttempts={}",
                    result.getId(),
                    result.getAttemptCount() + 1,
                    result.getMaxAttempts()
            );

            result = retryTransactionUseCase.execute(transactionId);
        }

        if (result.getStatus() == TransactionStatus.DEAD_LETTER) {

            log.error(
                    "Falha definitiva. transactionId={}, failureType={}",
                    result.getId(),
                    result.getFailureType()
            );

            throw new DeadLetterTransactionException(
                    result.getId(),
                    result.getFailureMessage()
            );
        }

        log.info(
                "Processamento finalizado. transactionId={}, status={}, attempts={}",
                result.getId(),
                result.getStatus(),
                result.getAttemptCount()
        );
    }
}