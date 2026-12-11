psql -v pass_worker="$PASSWORD_WORKER" -v ON_ERROR_STOP=1 \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" <<EOF

CREATE ROLE worker
WITH LOGIN
PASSWORD :'pass_worker';

GRANT CONNECT ON DATABASE $POSTGRES_DB TO worker;

GRANT USAGE ON SCHEMA base_handler TO worker;

GRANT SELECT, INSERT, UPDATE ON TABLE
    base_handler.sessions
TO worker;

EOF