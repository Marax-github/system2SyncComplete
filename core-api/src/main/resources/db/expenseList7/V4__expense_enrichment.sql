-- Dane pobrania do osobnej tabeli (enrichment faktury)

CREATE TABLE IF NOT EXISTS expense_enrichment (
  expense_ext_id      BIGINT PRIMARY KEY REFERENCES expenses(ext_id) ON DELETE CASCADE,
  client_ext_id       BIGINT REFERENCES clients(ext_id),
  collection_amount   NUMERIC(12,2),
  collection_currency TEXT,
  collection_note     TEXT,
  updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_exp_enrich_client ON expense_enrichment (client_ext_id);
