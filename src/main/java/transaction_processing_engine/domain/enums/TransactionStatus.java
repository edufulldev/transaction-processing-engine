package transaction_processing_engine.domain.enums;

public enum TransactionStatus {

    PENDING,
    PROCESSING,
    SUCCESS,
    FAILED,
    RETRYING,
    DEAD_LETTER,
    CANCELLED
}
