package transaction_processing_engine.domain.exception;

public class InvalidStatusTransitionException extends DomainException{

    public InvalidStatusTransitionException(Enum<?> currentStatus, Enum<?> targetStatus) {

        super(String.format(
                "Transição de status inválida: %s -> %s",
                currentStatus,
                targetStatus
        ));
    }

}
