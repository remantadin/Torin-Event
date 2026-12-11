CREATE TABLE base_handler.handler_routing (
    handler_id BIGINT PRIMARY KEY REFERENCES base_handler.handlers(id),

    worker_id VARCHAR(255) NOT NULL REFERENCES base_handler.workers(worker_id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);