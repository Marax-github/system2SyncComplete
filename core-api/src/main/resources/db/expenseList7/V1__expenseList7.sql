-- V1__expenseList.sql

-- 1) Główna tabela
CREATE TABLE expenses (
  id               BIGSERIAL PRIMARY KEY,
  ext_id           BIGINT      NOT NULL,
  user_id          BIGINT,
  number           TEXT        NOT NULL,
  buyer_name       TEXT,
  sell_date        DATE,
  issue_date       DATE,
  created_at_api   TIMESTAMPTZ,
  price_gross      NUMERIC(12,2) NOT NULL,
  currency         VARCHAR(8)  NOT NULL,
  view_url         TEXT,
  inserted_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_expenses_ext UNIQUE (ext_id),
  CONSTRAINT chk_view_url_no_token CHECK (view_url IS NULL OR view_url NOT ILIKE '%api_token=%'),
  CONSTRAINT chk_currency_iso CHECK (currency ~ '^[A-Z]{3}$')
);

-- 2) Indeksy pod typowe zapytania/sync
CREATE INDEX idx_expenses_created_desc ON expenses (created_at_api DESC);
CREATE INDEX idx_expenses_sell_desc    ON expenses (sell_date DESC);
-- opcjonalnie, jeśli filtrujesz po użytkowniku + dacie:
-- CREATE INDEX idx_expenses_api_date_user ON expenses (created_at_api DESC, user_id);

-- 3) Trigger auto-aktualizacji updated_at
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_expenses_set_updated
BEFORE UPDATE ON expenses
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- 4) Kursor synchronizacji
CREATE TABLE sync_cursor (
  name            TEXT PRIMARY KEY,
  last_created_at TIMESTAMPTZ NOT NULL,
  last_sync_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed: start od epoki (zmień, jeśli chcesz)
INSERT INTO sync_cursor (name, last_created_at)
VALUES ('expenses', TIMESTAMPTZ '1970-01-01 00:00:00Z')
ON CONFLICT (name) DO NOTHING;
