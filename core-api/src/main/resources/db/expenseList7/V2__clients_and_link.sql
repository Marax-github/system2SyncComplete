-- Dodanie kolumny łączącej wydatki z klientem oraz tabela klientów

ALTER TABLE expenses ADD COLUMN IF NOT EXISTS client_ext_id BIGINT;
CREATE INDEX IF NOT EXISTS idx_expenses_client ON expenses (client_ext_id);

CREATE TABLE IF NOT EXISTS clients (
  id                  BIGSERIAL PRIMARY KEY,
  ext_id              BIGINT      NOT NULL,
  client_id           TEXT,
  name                TEXT,
  tax_no              TEXT,
  post_code           TEXT,
  city                TEXT,
  street              TEXT,
  first_name          TEXT,
  last_name           TEXT,
  country             TEXT,
  email               TEXT,
  phone               TEXT,
  www                 TEXT,
  created_at_api      TEXT,
  created_at_raw      TEXT,
  updated_at_api      TEXT,
  kind                TEXT,
  shortcut            TEXT,
  note                TEXT,
  use_delivery_address TEXT,
  delivery_address    TEXT,
  company             TEXT,
  mobile_phone        TEXT,
  tax_no_check        TEXT,
  balance             TEXT,
  inserted_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_clients_ext UNIQUE (ext_id)
);

CREATE OR REPLACE FUNCTION set_clients_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_clients_set_updated ON clients;
CREATE TRIGGER trg_clients_set_updated
BEFORE UPDATE ON clients
FOR EACH ROW EXECUTE FUNCTION set_clients_updated_at();
