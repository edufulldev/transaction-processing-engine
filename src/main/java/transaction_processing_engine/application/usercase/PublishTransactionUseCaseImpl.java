package transaction_processing_engine.application.usercase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.exception.InvalidStatusTransitionException;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.FindTransactionUseCase;
import transaction_processing_engine.domain.port.in.PublishTransactionUseCase;
import transaction_processing_engine.domain.port.out.TransactionPublisherPort;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublishTransactionUseCaseImpl implements PublishTransactionUseCase {

    private final FindTransactionUseCase findTransactionUseCase;
    private final TransactionPublisherPort transactionPublisherPort;

    @Override
    public void execute(UUID transactionId) {

        if(transactionId == null) {

            throw new IllegalArgumentException("O identificador da transação é obrigatório");
        }
        Transaction transaction = findTransactionUseCase.findById(transactionId);

        if(transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidStatusTransitionException(transaction.getStatus(), TransactionStatus.PROCESSING);
        }
        transactionPublisherPort.publish(transactionId);

        log.info(
                "Solicitação de processamento publicada. transactionId={}",
                transactionId
        );
    }
}
