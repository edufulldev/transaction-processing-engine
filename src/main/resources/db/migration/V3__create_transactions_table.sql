CREATE TABLE transaction_engine.transactions (

                                                 id UUID PRIMARY KEY,

                                                 order_id UUID NOT NULL,

                                                 status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                                                 failure_type VARCHAR(50),

                                                 failure_message TEXT,

                                                 attempt_count INTEGER NOT NULL DEFAULT 0,

                                                 max_attempts INTEGER NOT NULL,

                                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                                 updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                                 started_at TIMESTAMP WITH TIME ZONE,

                                                 finished_at TIMESTAMP WITH TIME ZONE,

                                                 CONSTRAINT fk_transactions_order
                                                     FOREIGN KEY (order_id)
                                                         REFERENCES transaction_engine.orders (id),

                                                 CONSTRAINT ck_transactions_status
                                                     CHECK (status IN (
                                                                       'PENDING',
                                                                       'PROCESSING',
                                                                       'SUCCESS',
                                                                       'FAILED',
                                                                       'RETRYING',
                                                                       'DEAD_LETTER',
                                                                       'CANCELLED'
                                                         )),

                                                 CONSTRAINT ck_transactions_failure_type
                                                     CHECK (failure_type IN (
                                                                             'VALIDATION_ERROR',
                                                                             'TIMEOUT',
                                                                             'EXTERNAL_SERVICE_UNAVAILABLE',
                                                                             'DATABASE_ERROR',
                                                                             'DUPLICATE_TRANSACTION',
                                                                             'BUSINESS_RULE_VIOLATION',
                                                                             'UNKNOWN_ERROR'
                                                         )),

                                                 CONSTRAINT ck_transactions_attempt_count
                                                     CHECK (attempt_count >= 0),

                                                 CONSTRAINT ck_transactions_max_attempts
                                                     CHECK (max_attempts > 0),

                                                 CONSTRAINT ck_transactions_attempt_limit
                                                     CHECK (attempt_count <= max_attempts)
);

CREATE INDEX idx_transactions_order_id
    ON transaction_engine.transactions (order_id);

CREATE INDEX idx_transactions_status
    ON transaction_engine.transactions (status);

CREATE INDEX idx_transactions_failure_type
    ON transaction_engine.transactions (failure_type);

CREATE INDEX idx_transactions_created_at
    ON transaction_engine.transactions (created_at);

CREATE INDEX idx_transactions_status_created_at
    ON transaction_engine.transactions (status, created_at);