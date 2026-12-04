package transaction_processing_engine.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "transaction.simulation")
public class TransactionSimulationProperties {

    private boolean enabled = true;

    private long processingTimeMs = 100;

    private Failure failure = new Failure();

    @Getter
    @Setter
    public static class Failure {

        private boolean enabled = false;

        private int timeoutPercentage = 15;

        private int externalServicePercentage = 10;

        private int validationPercentage = 8;

        private int databasePercentage = 5;

        private int duplicatePercentage = 2;

        public int getTotalPercentage() {

            return timeoutPercentage
                    + externalServicePercentage
                    + validationPercentage
                    + databasePercentage
                    + duplicatePercentage;
        }

        public int getSuccessPercentage() {

            return 100 - getTotalPercentage();
        }
    }
}