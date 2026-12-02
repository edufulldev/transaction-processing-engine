package transaction_processing_engine.domain.enums;

public enum FailureType {

    VALIDATION_ERROR,
    TIMEOUT,
    EXTERNAL_SERVICE_UNAVAILABLE,
    DATABASE_ERROR,
    DUPLICATE_TRANSACTION,
    BUSINESS_RULE_VIOLATION,
    UNKNOWN_ERROR
}
