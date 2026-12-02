package transaction_processing_engine.infrastructure.adapter.out.mapper;

import org.springframework.stereotype.Component;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.infrastructure.adapter.out.entity.OrderEntity;

@Component
public class OrderMapper {

    public OrderEntity toEntity(Order order) {

        return OrderEntity.builder()
                .id(order.getId())
                .externalId(order.getExternalId())
                .amount(order.getAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public Order toDomain(OrderEntity entity) {

        return Order.restore(
                entity.getId(),
                entity.getExternalId(),
                entity.getAmount(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
