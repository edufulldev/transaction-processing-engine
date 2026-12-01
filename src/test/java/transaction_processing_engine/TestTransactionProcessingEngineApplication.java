package transaction_processing_engine;

import org.springframework.boot.SpringApplication;

public class TestTransactionProcessingEngineApplication {

	public static void main(String[] args) {
		SpringApplication.from(TransactionProcessingEngineApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
