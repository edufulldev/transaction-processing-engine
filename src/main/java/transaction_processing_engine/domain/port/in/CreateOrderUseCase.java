package transaction_processing_engine.domain.port.in;

import transaction_processing_engine.domain.model.Order;

import java.math.BigDecimal;

public interface CreateOrderUseCase {

    Order execute(String externalId, BigDecimal amount);
}
