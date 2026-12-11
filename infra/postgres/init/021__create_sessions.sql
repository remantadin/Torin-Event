CREATE TABLE IF NOT EXISTS base_handler.sessions (
	phone VARCHAR(255) NOT NULL PRIMARY KEY,
	data bytea,
	created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
)