psql -v pass_debezium="$PASSWORD_DEBEZIUM" -v ON_ERROR_STOP=1 \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" <<EOF

CREATE ROLE debezium
WITH LOGIN
PASSWORD :'pass_debezium'
REPLICATION;

EOF