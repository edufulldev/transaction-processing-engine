package transaction_processing_engine.infrastructure.adapter.out.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.port.out.TransactionPublisherPort;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class KafkaTransactionProducer implements TransactionPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public KafkaTransactionProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${transaction.kafka.topic}") String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(UUID transactionId) {

        String message = transactionId.toString();

        try {
            var result = kafkaTemplate
                    .send(topic, message, message)
                    .get(10, TimeUnit.SECONDS);

            log.info(
                    "Transação publicada. transactionId={}, topic={}, partition={}, offset={}",
                    transactionId,
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Publicação da transação interrompida",
                    exception
            );

        } catch (ExecutionException | TimeoutException exception) {

            log.error(
                    "Falha ou ausência de confirmação da publicação. transactionId={}",
                    transactionId,
                    exception
            );

            throw new IllegalStateException(
                    "Não foi possível confirmar a publicação da transação",
                    exception
            );
        }
    }
}