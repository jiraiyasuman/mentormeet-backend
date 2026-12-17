-- Apply after the mentor_availability table exists (V2 or an earlier schema).
-- Old installations have a NOT NULL created_at column with no default.
-- New installations of the original V2 migration may lack the column entirely.
-- This migration keeps existing column values and uses the database clock
-- for future inserts. Rows on installations lacking the column receive the
-- migration time; their original creation time cannot be reconstructed.

ALTER TABLE public.mentor_availability
    ADD COLUMN IF NOT EXISTS created_at timestamptz NOT NULL
    DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE public.mentor_availability
    ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
