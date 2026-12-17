-- MentorMeet durable chat. Supabase PostgreSQL, server-side access only.
CREATE TABLE IF NOT EXISTS public.session_messages (
    id varchar(64) PRIMARY KEY,
    session_id uuid NOT NULL REFERENCES public.sessions(id),
    sender_id uuid NOT NULL,
    sender_role varchar(20) NOT NULL CHECK (sender_role IN ('MENTOR','STUDENT')),
    client_msg_id uuid NOT NULL,
    sequence bigint NOT NULL CHECK (sequence > 0),
    type varchar(20) NOT NULL CHECK (type IN ('TEXT','CODE','SYSTEM')),
    language varchar(20) CHECK (language IN ('JAVASCRIPT','PYTHON','JAVA')),
    content text NOT NULL CHECK (octet_length(content) BETWEEN 1 AND 20000 AND content ~ '[^[:space:]]'),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_chat_language CHECK ((type='CODE') = (language IS NOT NULL)),
    CONSTRAINT uq_chat_sequence UNIQUE(session_id,sequence),
    CONSTRAINT uq_chat_retry UNIQUE(session_id,sender_role,sender_id,client_msg_id)
);

-- The unique session/sequence index also supports both direction cursor queries.
-- Sender ID must be the registered participant for the claimed role, including
-- imported records. SessionGuard enforces active account and mentorship in Java.
CREATE OR REPLACE FUNCTION public.check_session_message_participant()
RETURNS trigger LANGUAGE plpgsql SET search_path=pg_catalog,public AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM public.sessions s WHERE s.id=NEW.session_id
        AND ((NEW.sender_role='MENTOR' AND s.mentor_id=NEW.sender_id)
          OR (NEW.sender_role='STUDENT' AND s.student_id=NEW.sender_id))) THEN
        RAISE EXCEPTION 'Chat sender is not a session participant' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;
DROP TRIGGER IF EXISTS check_session_message_participant ON public.session_messages;
CREATE TRIGGER check_session_message_participant
BEFORE INSERT OR UPDATE ON public.session_messages
FOR EACH ROW EXECUTE FUNCTION public.check_session_message_participant();

ALTER TABLE public.session_messages ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE public.session_messages FROM PUBLIC;
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname='anon') THEN
        EXECUTE 'REVOKE ALL ON TABLE public.session_messages FROM anon';
    END IF;
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname='authenticated') THEN
        EXECUTE 'REVOKE ALL ON TABLE public.session_messages FROM authenticated';
    END IF;
END $$;
-- The JDBC table owner can read/write. No public Supabase Data API policy.
