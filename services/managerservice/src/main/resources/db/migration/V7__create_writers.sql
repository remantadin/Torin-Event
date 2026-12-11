CREATE TABLE base_handler.writers (
    writer_id VARCHAR(255) PRIMARY KEY,

    status VARCHAR(32) NOT NULL,
	
    last_heartbeat TIMESTAMPTZ NOT NULL DEFAULT now(),

    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);