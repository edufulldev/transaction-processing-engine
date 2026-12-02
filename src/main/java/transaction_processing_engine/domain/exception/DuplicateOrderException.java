package transaction_processing_engine.domain.exception;

public class DuplicateOrderException extends DomainException{

    public DuplicateOrderException(String externalId) {

        super("Já existe um pedido com o identificador externo: " + externalId);
    }
}
