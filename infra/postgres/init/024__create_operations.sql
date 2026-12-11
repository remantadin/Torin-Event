CREATE TABLE IF NOT EXISTS base_handler.operations (
    id UUID PRIMARY KEY,

    handler_id BIGINT,

    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
	stage VARCHAR(32),
	input_config JSONB,
	message TEXT,

    worker_id VARCHAR(255),

    deadline_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    error TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX active_handler_operation
ON base_handler.operations(handler_id)
WHERE status IN ('RUNNING', 'CANCELLING');

CREATE UNIQUE INDEX active_create_session
ON base_handler.operations (type)
WHERE type = 'CREATE_SESSION'
  AND status IN ('RUNNING', 'CANCELLING');