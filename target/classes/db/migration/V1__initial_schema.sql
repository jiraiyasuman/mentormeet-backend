-- Mentor Meet: initial PostgreSQL schema for an empty database.

-- Uses Spring Boot default snake_case physical naming.

-- MongoDB and Redis are managed separately.

SET LOCAL search_path TO public;

CREATE TABLE mentor_user (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    username varchar(30) NOT NULL CHECK (username ~ '^[a-z0-9_]{4,30}$'),
    full_name varchar(100) NOT NULL,
    email varchar(150) NOT NULL,
    password varchar(255) NOT NULL,
    specialization varchar(100),
    qualification varchar(255),
    years_of_experience integer,
    role varchar(255) DEFAULT 'MENTOR' CHECK (role IN ('MENTOR')),
    status varchar(255) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DISABLED', 'LOCKED', 'PENDING_VERIFICATION')),
    CONSTRAINT uk_mentor_username UNIQUE (username),
    CONSTRAINT uk_mentor_email UNIQUE (email),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE student_user (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    username varchar(30) NOT NULL CHECK (username ~ '^[a-z0-9_]{4,30}$'),
    full_name varchar(100) NOT NULL,
    email varchar(150) NOT NULL,
    password_hash varchar(255) NOT NULL,
    specialization varchar(100),
    institution varchar(150),
    course varchar(100),
    learning_goal varchar(500),
    profile_image_url varchar(500),
    status varchar(30) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DISABLED', 'LOCKED', 'PENDING_VERIFICATION')),
    CONSTRAINT uk_student_username UNIQUE (username),
    CONSTRAINT uk_student_email UNIQUE (email),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE mentorships (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL REFERENCES student_user(id),
    mentor_id uuid NOT NULL REFERENCES mentor_user(id),
    status varchar(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED', 'SUSPENDED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT uk_student_mentor UNIQUE (student_id, mentor_id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE sessions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL REFERENCES student_user(id),
    mentor_id uuid NOT NULL REFERENCES mentor_user(id),
    initiated_by varchar(255) NOT NULL CHECK (initiated_by IN ('MENTOR', 'STUDENT')),
    room_id uuid NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    join_token_hash varchar(64),
    status varchar(255) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'RINGING', 'ACTIVE', 'DECLINED', 'MISSED', 'CANCELLED', 'ENDED')),
    scheduled_start timestamptz NOT NULL,
    duration_min integer NOT NULL CHECK (duration_min > 0),
    ringing_deadline timestamptz,
    started_at timestamptz,
    ended_at timestamptz,
    editor_locked boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE code_document (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id uuid NOT NULL UNIQUE REFERENCES sessions(id),
    language varchar(255) NOT NULL CHECK (language IN ('JAVASCRIPT', 'PYTHON', 'JAVA')),
    snapshot bytea NOT NULL,
    revision bigint NOT NULL DEFAULT 0 CHECK (revision >= 0),
    last_stream_id varchar(255),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE execution_runs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id uuid NOT NULL REFERENCES sessions(id),
    requested_by_mentor uuid REFERENCES mentor_user(id),
    requested_by_student uuid REFERENCES student_user(id),
    language varchar(255) NOT NULL CHECK (language IN ('JAVASCRIPT', 'PYTHON', 'JAVA')),
    status varchar(255) NOT NULL DEFAULT 'QUEUED' CHECK (status IN ('QUEUED', 'RUNNING', 'SUCCEEDED', 'FAILED', 'TIMED_OUT')),
    output text,
    exit_code integer,
    started_at timestamptz,
    finished_at timestamptz,
    CONSTRAINT ck_execution_owner CHECK (num_nonnulls(requested_by_mentor, requested_by_student) = 1),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE refresh_tokens (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    mentor_id uuid REFERENCES mentor_user(id),
    student_id uuid REFERENCES student_user(id),
    family_id uuid NOT NULL,
    token_hash varchar(64) NOT NULL UNIQUE,
    expires_at timestamptz NOT NULL,
    revoked_at timestamptz,
    used_at timestamptz,
    replaced_by_id uuid REFERENCES refresh_tokens(id) ON DELETE SET NULL,
    CONSTRAINT ck_refresh_owner CHECK (num_nonnulls(mentor_id, student_id) = 1),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE mentor_password_reset_token (
    id integer GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    token varchar(255) NOT NULL UNIQUE,
    expiry_date_time timestamp without time zone NOT NULL,
    mentor_user uuid NOT NULL UNIQUE REFERENCES mentor_user(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE student_password_reset_token (
    id integer GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    token varchar(255) NOT NULL UNIQUE,
    expiry_date_time timestamp without time zone NOT NULL,
    student_user uuid NOT NULL UNIQUE REFERENCES student_user(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE TABLE audit_logs (
    audit_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_name varchar(255) NOT NULL,
    entity_id varchar(255) NOT NULL,
    audit_action varchar(255) NOT NULL CHECK (audit_action IN ('CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGIN_FAILED', 'LOGOUT', 'TOKEN_REFRESH', 'CALL_INITIATED', 'CALL_DECLINED', 'CALL_MISSED', 'SESSION_ENDED', 'MESSAGE_SENT', 'EDITOR_SNAPSHOT', 'CODE_EXECUTED', 'ACCESS_DENIED')),
    audit_outcome varchar(255) NOT NULL CHECK (audit_outcome IN ('SUCCESS', 'FAILURE')),
    changed_by varchar(255) NOT NULL,
    change_time varchar(255) NOT NULL,
    correlation_id varchar(255) NOT NULL,
    detail varchar(255) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    updated_by varchar(255) NOT NULL DEFAULT 'SYSTEM',
    version bigint NOT NULL DEFAULT 0
);

CREATE INDEX idx_mentorship_student ON mentorships (student_id);

CREATE INDEX idx_mentorship_mentor ON mentorships (mentor_id);

CREATE INDEX idx_mentorship_mentor_status ON mentorships (mentor_id,status);

CREATE INDEX idx_mentorship_student_status ON mentorships (student_id,status);

CREATE INDEX idx_session_student ON sessions (student_id);

CREATE INDEX idx_session_mentor ON sessions (mentor_id);

CREATE INDEX idx_session_status ON sessions (status);

CREATE INDEX idx_session_scheduled_start ON sessions (scheduled_start);

CREATE INDEX idx_session_ringing_deadline ON sessions (status,ringing_deadline);

CREATE INDEX idx_execution_session ON execution_runs (session_id);

CREATE INDEX idx_execution_mentor ON execution_runs (requested_by_mentor);

CREATE INDEX idx_execution_student ON execution_runs (requested_by_student);

CREATE INDEX idx_execution_queue ON execution_runs (status,created_at);

CREATE INDEX idx_refresh_family ON refresh_tokens (family_id);

CREATE INDEX idx_refresh_mentor ON refresh_tokens (mentor_id);

CREATE INDEX idx_refresh_student ON refresh_tokens (student_id);

CREATE INDEX idx_refresh_expiry ON refresh_tokens (expires_at);

CREATE INDEX idx_audit_entity ON audit_logs (entity_name,entity_id);

CREATE INDEX idx_audit_time ON audit_logs (change_time);

CREATE INDEX idx_audit_correlation ON audit_logs (correlation_id);

CREATE INDEX idx_audit_created ON audit_logs (created_at);

CREATE INDEX idx_audit_actor ON audit_logs (changed_by,created_at);

CREATE UNIQUE INDEX uq_busy_mentor ON sessions (mentor_id) WHERE status IN ('RINGING', 'ACTIVE');

CREATE INDEX idx_mentor_reset_expiry ON mentor_password_reset_token (expiry_date_time);

CREATE UNIQUE INDEX uq_busy_student ON sessions (student_id) WHERE status IN ('RINGING', 'ACTIVE');

CREATE INDEX idx_student_reset_expiry ON student_password_reset_token (expiry_date_time);

-- Backend-only tables: prevent default Supabase Data API roles from accessing rows.
-- The trusted JDBC role must own these tables or have appropriate grants and RLS policies.

ALTER TABLE mentor_user ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE mentor_user FROM anon, authenticated;

ALTER TABLE student_user ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE student_user FROM anon, authenticated;

ALTER TABLE mentorships ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE mentorships FROM anon, authenticated;

ALTER TABLE sessions ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE sessions FROM anon, authenticated;

ALTER TABLE code_document ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE code_document FROM anon, authenticated;

ALTER TABLE execution_runs ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE execution_runs FROM anon, authenticated;

ALTER TABLE refresh_tokens ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE refresh_tokens FROM anon, authenticated;

ALTER TABLE mentor_password_reset_token ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE mentor_password_reset_token FROM anon, authenticated;

ALTER TABLE student_password_reset_token ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE student_password_reset_token FROM anon, authenticated;

ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON TABLE audit_logs FROM anon, authenticated;
