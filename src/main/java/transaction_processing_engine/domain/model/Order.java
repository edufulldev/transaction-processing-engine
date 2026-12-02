package transaction_processing_engine.domain.model;

import transaction_processing_engine.domain.enums.OrderStatus;
import transaction_processing_engine.domain.exception.InvalidStatusTransitionException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Order {

    private final UUID id;
    private final String externalId;
    private final BigDecimal amount;
    private OrderStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public Order(String externalId, BigDecimal amount) {

        validateExternalId(externalId);
        validateAmount(amount);

        this.id = UUID.randomUUID();
        this.externalId = externalId;
        this.amount = amount;
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    private Order(
            UUID id,
            String externalId,
            BigDecimal amount,
            OrderStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {

        validateExternalId(externalId);
        validateAmount(amount);

        this.id = Objects.requireNonNull(id);
        this.externalId = externalId;
        this.amount = amount;
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Order restore(
            UUID id,
            String externalId,
            BigDecimal amount,
            OrderStatus status,
            Instant createdAt,            Instant updatedAt
    ) {

        return new Order(
                id,
                externalId,
                amount,
                status,
                createdAt,
                updatedAt
        );
    }

    public void startProcessing() {
        transitionTo(
                OrderStatus.PENDING,
                OrderStatus.PROCESSING
        );
    }

    public void complete() {
        transitionTo(
                OrderStatus.PROCESSING,
                OrderStatus.COMPLETED
        );
    }

    public void fail() {
        transitionTo(
                OrderStatus.PROCESSING,
                OrderStatus.FAILED
        );
    }

    public void cancel() {
        transitionTo(
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        );
    }

    private void transitionTo(
            OrderStatus expectedStatus,
            OrderStatus targetStatus
    ) {

        if (this.status != expectedStatus) {
            throw new InvalidStatusTransitionException(
                    this.status,
                    targetStatus
            );
        }

        this.status = targetStatus;
        this.updatedAt = Instant.now();
    }

    private static void validateExternalId(String externalId) {

        if (externalId == null || externalId.isBlank()) {
            throw new IllegalArgumentException(
                    "O identificador externo é obrigatório"
            );
        }
    }

    private static void validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "O valor do pedido deve ser maior que zero"
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public String getExternalId() {
        return externalId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Order order)) {
            return false;
        }

        return id.equals(order.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}