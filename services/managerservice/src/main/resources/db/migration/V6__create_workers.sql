CREATE TABLE base_handler.workers (
    worker_id VARCHAR(255) PRIMARY KEY,

    status VARCHAR(32) NOT NULL,
	
	hostname VARCHAR(255),

    capacity INT NOT NULL,
    active_handlers INT NOT NULL DEFAULT 0,

    last_heartbeat TIMESTAMPTZ NOT NULL DEFAULT now(),

    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);