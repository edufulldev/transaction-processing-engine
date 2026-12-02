package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.model.Order;

import java.util.UUID;

public interface FindOrderUseCase {

    Order findById(UUID id);
    Order findByExternalId(String externalId);
}
