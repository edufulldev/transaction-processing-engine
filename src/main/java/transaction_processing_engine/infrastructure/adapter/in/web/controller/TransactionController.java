package transaction_processing_engine.infrastructure.adapter.in.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import transaction_processing_engine.domain.enums.TransactionStatus;
import transaction_processing_engine.domain.port.in.FindTransactionUseCase;
import transaction_processing_engine.domain.port.in.TransactionStatisticsUseCase;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.TransactionAttemptResponse;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.TransactionResponse;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.TransactionStatisticsResponse;
import transaction_processing_engine.domain.model.Transaction;
import transaction_processing_engine.domain.port.in.ProcessTransactionUseCase;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import transaction_processing_engine.domain.port.in.ProcessBatchUseCase;
import transaction_processing_engine.domain.model.BatchProcessingResult;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.request.BatchProcessingRequest;
import transaction_processing_engine.infrastructure.adapter.in.web.dto.response.BatchProcessingResponse;
import transaction_processing_engine.domain.port.in.RetryTransactionUseCase;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final FindTransactionUseCase findTransactionUseCase;
    private final TransactionStatisticsUseCase statisticsUseCase;
    private final ProcessTransactionUseCase processTransactionUseCase;
    private final ProcessBatchUseCase processBatchUseCase;
    private final RetryTransactionUseCase retryTransactionUseCase;

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(TransactionResponse.fromDomain(findTransactionUseCase.findById(id)));
    }
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> findByStatus(
            @RequestParam TransactionStatus status,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int limit
    ) {
        List<TransactionResponse> transactions = findTransactionUseCase
                        .findByStatus(status, offset, limit)
                        .stream()
                        .map(TransactionResponse::fromDomain)
                        .toList();
        return ResponseEntity.ok(transactions);
    }
    @GetMapping("/failed")
    public ResponseEntity<List<TransactionResponse>> findFailed(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return findByStatus(
                TransactionStatus.FAILED,
                offset,
                limit
        );
    }
    @GetMapping("/{id}/attempts")
    public ResponseEntity<List<TransactionAttemptResponse>> findAttempts(@PathVariable UUID id) {

        List<TransactionAttemptResponse> attempts = findTransactionUseCase.findAttempts(id)
                        .stream()
                        .map(TransactionAttemptResponse::fromDomain)
                        .toList();
        return ResponseEntity.ok(attempts);
    }
    @GetMapping("/summary")
    public ResponseEntity<TransactionStatisticsResponse> summary() {

        return ResponseEntity.ok(
                TransactionStatisticsResponse.from(
                        statisticsUseCase.countGroupedByStatus())
        );
    }
    @PostMapping("/{id}/process")
    public ResponseEntity<TransactionResponse> process(@PathVariable UUID id) {

        Transaction transaction = processTransactionUseCase.execute(id);

        return ResponseEntity.ok(TransactionResponse.fromDomain(transaction));
    }
    @PostMapping("/batch/process")
    public ResponseEntity<BatchProcessingResponse> processBatch(
            @Valid @RequestBody BatchProcessingRequest request
    ) {

        BatchProcessingResult result =
                processBatchUseCase.execute(request.limit());

        return ResponseEntity.ok(
                BatchProcessingResponse.fromDomain(result)
        );
    }
    @PostMapping("/{id}/retry")
    public ResponseEntity<TransactionResponse> retry(@PathVariable UUID id) {

        Transaction transaction = retryTransactionUseCase.execute(id);

        return ResponseEntity.ok(TransactionResponse.fromDomain(transaction));
    }

    @PostMapping("/batch/process/concurrent")
    public ResponseEntity<BatchProcessingResponse> processBatchConcurrent(
            @Valid @RequestBody BatchProcessingRequest request) {

        BatchProcessingResult result = processBatchUseCase.executeConcurrent(request.limit());

        return ResponseEntity.ok(BatchProcessingResponse.fromDomain(result));
    }
}
