-- PostgreSQL / Supabase; keep V1 unchanged.

CREATE TABLE IF NOT EXISTS public.mentor_availability (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    mentor_id uuid NOT NULL REFERENCES public.mentor_user(id),
    start_time timestamptz NOT NULL,
    end_time timestamptz NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_mentor_availability_time CHECK (
        end_time > start_time
        AND end_time - start_time >= interval '1 minute'
        AND end_time - start_time <= interval '120 minutes'
        AND mod(extract(epoch FROM (end_time - start_time)), 60) = 0
    )
);

CREATE INDEX IF NOT EXISTS idx_mentor_availability_lookup
    ON public.mentor_availability (mentor_id, start_time, end_time);

-- Backend-only access, following the existing Supabase V1 policy.
ALTER TABLE public.mentor_availability ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE public.mentor_availability FROM anon, authenticated;
