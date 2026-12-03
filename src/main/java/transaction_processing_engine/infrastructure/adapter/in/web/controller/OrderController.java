package transaction_processing_engine.infrastructure.adapter.in.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import transaction_processing_engine.domain.model.Order;
import transaction_processing_engine.domain.port.in.CreateOrderUseCase;
import transaction_processing_engine.domain.port.in.FindOrderUseCase;
import transaction_processing_engine.domain.port.in.FindTransactionUseCase;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.request.CreateOrderRequest;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.OrderResponse;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.TransactionResponse;
import transaction_processing_engine.domain.port.in.CreateBatchOrdersUseCase;
import transaction_processing_engine.domain.model.BatchCreationResult;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.request.BatchCreationRequest;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.BatchCreationResponse;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final FindOrderUseCase findOrderUseCase;
    private final FindTransactionUseCase findTransactionUseCase;
    private final CreateBatchOrdersUseCase createBatchOrdersUseCase;

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {

        Order order = createOrderUseCase.execute(request.externalId(), request.amount());

        URI location = URI.create("/api/orders/" + order.getId());

        return ResponseEntity.created(location)
                .body(OrderResponse.fromDomain(order));
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(@PathVariable UUID id) {

        Order order = findOrderUseCase.findById(id);

        return ResponseEntity.ok(OrderResponse.fromDomain(order));
    }
    @GetMapping("/external/{externalId}")
    public ResponseEntity<OrderResponse> findByExternalId(
            @PathVariable String externalId
    ) {

        Order order = findOrderUseCase.findByExternalId(externalId);

        return ResponseEntity.ok(OrderResponse.fromDomain(order));
    }
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> findTransactions(@PathVariable UUID id) {

        List<TransactionResponse> transactions =
                findTransactionUseCase.findByOrderId(id)
                        .stream()
                        .map(TransactionResponse::fromDomain)
                        .toList();

        return ResponseEntity.ok(transactions);
    }
    @PostMapping("/batch")
    public ResponseEntity<BatchCreationResponse> createBatch(
            @Valid @RequestBody BatchCreationRequest request
    ) {

        BatchCreationResult result =
                createBatchOrdersUseCase.execute(request.quantity());

        return ResponseEntity.ok(
                BatchCreationResponse.fromDomain(result)
        );
    }
}
