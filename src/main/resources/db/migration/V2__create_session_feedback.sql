-- PostgreSQL / Supabase; keep V1 unchanged.
-- For a Flyway-managed database, run this through Flyway.
-- For an existing schema without Flyway history, see README.md.

CREATE TABLE IF NOT EXISTS public.session_feedback (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id uuid NOT NULL REFERENCES public.sessions(id),
    author_role varchar(20) NOT NULL
        CHECK (author_role IN ('MENTOR', 'STUDENT')),
    rating integer NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comments varchar(1000) NOT NULL
        CHECK (length(btrim(comments)) > 0),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- A session can have at most one feedback submission per participant role.
CREATE UNIQUE INDEX IF NOT EXISTS uq_session_feedback_author
    ON public.session_feedback (session_id, author_role);

-- Backend-only access, following the existing Supabase V1 policy.
ALTER TABLE public.session_feedback ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE public.session_feedback FROM anon, authenticated;
