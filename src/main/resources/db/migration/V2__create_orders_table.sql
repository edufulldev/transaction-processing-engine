CREATE TABLE transaction_engine.orders (

                                           id UUID PRIMARY KEY,

                                           external_id VARCHAR(100) NOT NULL,

                                           amount NUMERIC(19, 2) NOT NULL,

                                           status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                           updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                           CONSTRAINT uk_orders_external_id
                                               UNIQUE (external_id),

                                           CONSTRAINT ck_orders_amount
                                               CHECK (amount > 0),

                                           CONSTRAINT ck_orders_status
                                               CHECK (status IN (
                                                                 'PENDING',
                                                                 'PROCESSING',
                                                                 'COMPLETED',
                                                                 'FAILED',
                                                                 'CANCELLED'
                                                   ))
);

CREATE INDEX idx_orders_status
    ON transaction_engine.orders (status);

CREATE INDEX idx_orders_created_at
    ON transaction_engine.orders (created_at);