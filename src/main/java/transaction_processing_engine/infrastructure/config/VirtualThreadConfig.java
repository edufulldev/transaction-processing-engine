package transaction_processing_engine.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class VirtualThreadConfig {

    @Bean(name = "transactionExecutor", destroyMethod = "close")
    public ExecutorService transactionExecutor() {

        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
