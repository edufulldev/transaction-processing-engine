package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import transaction_processing_engine.domain.enums.OrderStatus;
import transaction_processing_engine.domain.model.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(

        UUID id,
        String externalId,
        BigDecimal amount,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static OrderResponse fromDomain(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getExternalId(),
                order.getAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
