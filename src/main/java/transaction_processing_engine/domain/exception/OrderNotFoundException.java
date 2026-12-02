package transaction_processing_engine.domain.exception;

import java.util.UUID;

public class OrderNotFoundException extends DomainException{

    public OrderNotFoundException(UUID id) {

        super("Pedido não encontrado: " + id);
    }

    public OrderNotFoundException(String externalId) {

        super("Pedido não encontrado com o identificador externo: " + externalId);
    }
}
