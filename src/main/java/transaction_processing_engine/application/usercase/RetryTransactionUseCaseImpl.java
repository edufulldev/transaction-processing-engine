package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import transaction_processing_engine.application.service.TransactionProcessingService;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import transaction_processing_engine.domain.port.in.RetryTransactionUseCase;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryTransactionUseCaseImpl implements RetryTransactionUseCase {

    private final TransactionProcessingService processingService;
    private final ProcessTransactionUseCase processTransactionUseCase;

    @Override
    public Transaction execute(UUID transactionId) {

        if(transactionId == null) {
            throw new IllegalArgumentException("O identificador da transação é obrigatório");
        }
        processingService.scheduleRetry(transactionId);
        log.info(
                "Iniciando reprocessamento. transactionId={}",
                transactionId);

        return processTransactionUseCase.execute(transactionId);
    }
}
