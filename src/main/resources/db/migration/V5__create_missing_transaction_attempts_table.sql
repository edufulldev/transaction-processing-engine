CREATE TABLE transaction_engine.transaction_attempts (

                                                         id UUID PRIMARY KEY,

                                                         transaction_id UUID NOT NULL,

                                                         attempt_number INTEGER NOT NULL,

                                                         status VARCHAR(30) NOT NULL DEFAULT 'PROCESSING',

                                                         failure_type VARCHAR(50),

                                                         failure_message TEXT,

                                                         started_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                                         finished_at TIMESTAMP WITH TIME ZONE,

                                                         duration_ms BIGINT,

                                                         CONSTRAINT fk_attempts_transaction
                                                             FOREIGN KEY (transaction_id)
                                                                 REFERENCES transaction_engine.transactions (id),

                                                         CONSTRAINT uk_attempts_transaction_number
                                                             UNIQUE (transaction_id, attempt_number),

                                                         CONSTRAINT ck_attempts_number
                                                             CHECK (attempt_number > 0),

                                                         CONSTRAINT ck_attempts_duration
                                                             CHECK (duration_ms >= 0),

                                                         CONSTRAINT ck_attempts_status
                                                             CHECK (status IN (
                                                                               'PROCESSING',
                                                                               'SUCCESS',
                                                                               'FAILED'
                                                                 )),

                                                         CONSTRAINT ck_attempts_failure_type
                                                             CHECK (failure_type IN (
                                                                                     'VALIDATION_ERROR',
                                                                                     'TIMEOUT',
                                                                                     'EXTERNAL_SERVICE_UNAVAILABLE',
                                                                                     'DATABASE_ERROR',
                                                                                     'DUPLICATE_TRANSACTION',
                                                                                     'BUSINESS_RULE_VIOLATION',
                                                                                     'UNKNOWN_ERROR'
                                                                 ))
);

CREATE INDEX idx_attempts_status
    ON transaction_engine.transaction_attempts (status);

CREATE INDEX idx_attempts_started_at
    ON transaction_engine.transaction_attempts (started_at);

CREATE INDEX idx_attempts_failure_type
    ON transaction_engine.transaction_attempts (failure_type);