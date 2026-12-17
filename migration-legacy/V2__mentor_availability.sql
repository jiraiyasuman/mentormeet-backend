-- Add the JDBC-backed booking calendar without changing V1 or existing records.
-- If a legacy table already exists, it must already have these compatible columns.
CREATE TABLE IF NOT EXISTS public.mentor_availability (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    mentor_id uuid NOT NULL REFERENCES public.mentor_user(id),
    start_time timestamptz NOT NULL,
    end_time timestamptz NOT NULL,
    CONSTRAINT ck_mentor_availability_duration CHECK (
        end_time >= start_time + interval '1 minute'
        AND end_time <= start_time + interval '120 minutes'
    )
);
CREATE INDEX IF NOT EXISTS idx_mentor_availability_mentor_start
    ON public.mentor_availability (mentor_id, start_time);
-- Match the protections on the existing Supabase backend-only tables.
ALTER TABLE public.mentor_availability ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE public.mentor_availability FROM PUBLIC;
DO $$
BEGIN
    IF EXISTS (SELECT FROM pg_roles WHERE rolname = 'anon') THEN
        EXECUTE 'REVOKE ALL ON TABLE public.mentor_availability FROM anon';
    END IF;
    IF EXISTS (SELECT FROM pg_roles WHERE rolname = 'authenticated') THEN
        EXECUTE 'REVOKE ALL ON TABLE public.mentor_availability FROM authenticated';
    END IF;
END $$;
