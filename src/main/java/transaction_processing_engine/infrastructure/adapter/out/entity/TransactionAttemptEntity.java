package transaction_processing_engine.infrastructure.adapter.out.entity;

import jakarta.persistence.*;
import lombok.*;
import transaction_processing_engine.domain.enums.AttemptStatus;
import transaction_processing_engine.domain.enums.FailureType;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_attempts", schema = "transaction_engine")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionAttemptEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "transaction_id", nullable = false, updatable = false)
    private UUID transactionId;

    @Column(name = "attempt_number", nullable = false, updatable = false)
    private int attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private AttemptStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_type", length = 50)
    private FailureType failureType;

    @Column(name = "failure_message", columnDefinition = "TEXT")
    private String failureMessage;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "duration_ms")
    private Long durationMs;
}
