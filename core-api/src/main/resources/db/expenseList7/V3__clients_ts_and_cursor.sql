-- Zmiana kolumn dat na timestamptz i kursor dla klientów

ALTER TABLE clients
  ALTER COLUMN created_at_api TYPE timestamptz USING nullif(created_at_api, '')::timestamptz,
  ALTER COLUMN created_at_raw TYPE timestamptz USING nullif(created_at_raw, '')::timestamptz,
  ALTER COLUMN updated_at_api TYPE timestamptz USING nullif(updated_at_api, '')::timestamptz;

CREATE INDEX IF NOT EXISTS idx_clients_updated_desc ON clients (updated_at_api DESC);

INSERT INTO sync_cursor (name, last_created_at)
VALUES ('clients', TIMESTAMPTZ '1970-01-01 00:00:00Z')
ON CONFLICT (name) DO NOTHING;
