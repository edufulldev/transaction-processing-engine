package transaction_processing_engine.infrastructure.adapter.out.processor;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.enums.FailureType;
import transaction_processing_engine.infrastructure.config.TransactionSimulationProperties;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
public class DeterministicFailureSimulator {

    private static final int CYCLE_SIZE = 100;
    private final TransactionSimulationProperties properties;
    private final AtomicLong executionCounter = new AtomicLong(0);

    @PostConstruct
    public void validateConfiguration() {

        var failure = properties.getFailure();

        validatePercentage(failure.getTimeoutPercentage());
        validatePercentage(failure.getExternalServicePercentage());
        validatePercentage(failure.getValidationPercentage());
        validatePercentage(failure.getDatabasePercentage());
        validatePercentage(failure.getDuplicatePercentage());

        if (failure.getTotalPercentage() > CYCLE_SIZE) {
            throw new IllegalStateException("O percentual total de falhas não pode exceder 100%");
        }
        if (properties.getProcessingTimeMs() < 0) {
            throw new IllegalStateException("O tempo de processamento não pode ser negativo");
        }
    }
    public Optional<FailureType> nextFailure() {

        var failure = properties.getFailure();

        if (!properties.isEnabled() || !failure.isEnabled()) {
            return Optional.empty();
        }

        long execution = executionCounter.getAndIncrement();
        int position = Math.floorMod(execution, CYCLE_SIZE) + 1;
        int threshold = failure.getSuccessPercentage();

        if (position <= threshold) {
            return Optional.empty();
        }

        threshold += failure.getTimeoutPercentage();

        if (position <= threshold) {
            return Optional.of(FailureType.TIMEOUT);
        }
        threshold += failure.getExternalServicePercentage();

        if (position <= threshold) {
            return Optional.of(
                    FailureType.EXTERNAL_SERVICE_UNAVAILABLE
            );
        }
        threshold += failure.getValidationPercentage();

        if (position <= threshold) {
            return Optional.of(FailureType.VALIDATION_ERROR);
        }

        threshold += failure.getDatabasePercentage();

        if (position <= threshold) {
            return Optional.of(FailureType.DATABASE_ERROR);
        }
        threshold += failure.getDuplicatePercentage();
        if (position <= threshold) {
            return Optional.of(FailureType.DUPLICATE_TRANSACTION);
        }
        return Optional.empty();
    }
    private void validatePercentage(int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalStateException(
                    "Percentual de falha inválido: " + percentage
            );
        }
    }
}
