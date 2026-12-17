#!/usr/bin/env python3
"""Import mongoexport newline-delimited Extended JSON into PostgreSQL.

Default database mode is a rollback-only dry run. --validate-only needs no
database, --apply commits. Stop all chat writers and retain original backups.
Requires psycopg only for database access.
"""
import argparse
import base64
from datetime import datetime, timezone, timedelta
import json
import os
from pathlib import Path
import sys
import uuid

COLS = ("id", "session_id", "sender_id", "sender_role", "client_msg_id",
        "sequence", "type", "language", "content", "created_at")
SQL_INSERT = ("INSERT INTO public.session_messages (" + ",".join(COLS) +
              ") VALUES (" + ",".join(["%s"] * len(COLS)) +
              ") ON CONFLICT (id) DO NOTHING RETURNING id")
SQL_SELECT = "SELECT " + ",".join(COLS) + " FROM public.session_messages WHERE id=%s"

def as_uuid(value):
    if isinstance(value, dict):
        if "$uuid" in value:
            return uuid.UUID(value["$uuid"])
        raw = value.get("$binary")
        if isinstance(raw, dict) and raw.get("subType") == "04":
            return uuid.UUID(bytes=base64.b64decode(raw["base64"], validate=True))
        raise ValueError("unsupported UUID representation (requires standard subtype 04)")
    return uuid.UUID(str(value))

def integer(value):
    if isinstance(value, dict):
        if "$numberLong" in value:
            value = value["$numberLong"]
        elif "$numberInt" in value:
            value = value["$numberInt"]
        else:
            raise ValueError("unsupported sequence number")
    if type(value) not in (str, int):
        raise ValueError("sequence must be an integer")
    return int(value)

def timestamp(value):
    if isinstance(value, dict):
        value = value["$date"]
    if isinstance(value, dict) or isinstance(value, int):
        return datetime(1970, 1, 1, tzinfo=timezone.utc) + timedelta(milliseconds=integer(value))
    result = datetime.fromisoformat(value.replace("Z", "+00:00"))
    if result.tzinfo is None:
        raise ValueError("createdAt must include a timezone")
    return result.astimezone(timezone.utc)

def parse(doc):
    raw = doc["_id"]
    if isinstance(raw, dict):
        if "$oid" not in raw:
            raise ValueError("unsupported Mongo _id")
        raw = raw["$oid"]
    if not isinstance(raw, str) or not 1 <= len(raw) <= 64 or "\0" in raw:
        raise ValueError("invalid Mongo _id")
    session = as_uuid(doc["sessionId"])
    sender = as_uuid(doc["senderId"])
    client = as_uuid(doc["clientMsgId"])
    role, kind, lang = doc["senderRole"], doc["type"], doc.get("language")
    sequence = integer(doc["sequence"])
    content = doc["content"]
    if role not in ("MENTOR", "STUDENT") or kind not in ("TEXT", "CODE", "SYSTEM"):
        raise ValueError("unsupported sender role or message type")
    if (kind == "CODE") != (lang is not None) or (lang is not None and lang not in ("JAVA", "JAVASCRIPT", "PYTHON")):
        raise ValueError("invalid language")
    if not 1 <= sequence <= 2**53 - 1:
        raise ValueError("invalid or browser-unsafe sequence")
    if not isinstance(content, str) or not content.strip() or "\0" in content or len(content.encode("utf-8")) > 20000:
        raise ValueError("invalid message content")
    return (raw, session, sender, role, client, sequence, kind, lang, content, timestamp(doc["createdAt"]))

def rows(path):
    with path.open(encoding="utf-8") as f:
        for line_no, line in enumerate(f, 1):
            if not line.strip():
                continue
            try:
                yield line_no, parse(json.loads(line))
            except (ValueError, KeyError, TypeError, OverflowError) as exc:
                # No private content or secrets in console logs.
                raise ValueError(f"Invalid export record at line {line_no} ({type(exc).__name__})") from None

def run(path, validate_only, apply):
    if validate_only:
        count = sum(1 for _ in rows(path))
        print(f"Validated {count} export records. No database connection made.")
        return
    import psycopg
    dsn = os.environ.get("CHAT_IMPORT_DSN")
    if not dsn:
        raise ValueError("Set private CHAT_IMPORT_DSN for the Supabase PostgreSQL connection")
    inserted = existing = 0
    line_no = 0
    with psycopg.connect(dsn) as conn:
        try:
            with conn.cursor() as cur:
                cur.execute("SET LOCAL lock_timeout='10s'")
                cur.execute("LOCK TABLE public.session_messages IN SHARE ROW EXCLUSIVE MODE")
                for line_no, record in rows(path):
                    cur.execute(SQL_INSERT, record)
                    if cur.fetchone():
                        inserted += 1
                    else:
                        cur.execute(SQL_SELECT, (record[0],))
                        if cur.fetchone() != record:
                            raise ValueError(f"Conflicting existing message at line {line_no}")
                        existing += 1
            if apply:
                conn.commit()
                print(f"Committed {inserted} new messages; {existing} exact duplicates already present.")
            else:
                conn.rollback()
                print(f"Dry run rolled back: {inserted} insertable, {existing} exact duplicates.")
        except Exception as exc:
            conn.rollback()
            if isinstance(exc, ValueError):
                raise
            # Do not print SQL interpolated data or PostgreSQL detail containing messages.
            raise ValueError(f"Import rolled back near line {line_no}: {type(exc).__name__}. Check schema, session membership, and unique sequences.") from None

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("export", type=Path)
    group=p.add_mutually_exclusive_group()
    group.add_argument("--validate-only", action="store_true")
    group.add_argument("--apply", action="store_true")
    args=p.parse_args()
    try:
        run(args.export, args.validate_only, args.apply)
    except ValueError as e:
        print(str(e), file=sys.stderr)
        return 1
    except Exception as e:
        print(f"Import failed ({type(e).__name__}). Check required tooling and connection configuration.",file=sys.stderr)
        return 1
    return 0

if __name__ == "__main__":
    sys.exit(main())
