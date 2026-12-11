CREATE TABLE base_handler.outbox_messages (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    aggregate_type VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    payload JSONB NOT NULL,
    traceparent VARCHAR(128),
	created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);