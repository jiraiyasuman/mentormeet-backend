# MentorMeet backend — secure video meeting and session lifecycle patch

For the uploaded backend-mentor-meet(8).zip and mentormeet-frontend(4).zip.
This is a source overlay, not a standalone backend. Your existing dependencies,
database, users, authentication, registration, and configuration are retained.

## Why both video requests failed

The old JS posted {"sessionId":"..."} to /api/v1/zego/token but the controller
was mapped to /api/v1/meetings/token and expected roomID and create. A session ID
and a provider room ID are different UUIDs. The old JS expected different
response property capitalization and the server required an external token
issuer without configuration.

Now POST /api/v1/meetings/token accepts the session UUID and looks up the
server-owned room. /api/v1/zego/token is an alias with the same new contract.
A successful response contains status, data.appId, data.token, data.roomId,
data.userId, data.userName, data.sessionId, data.expiresAt and data.endsAt.
Both users join the same provider room and have distinct role-prefixed IDs.
A valid authentication token, an active account, an accepted mentorship and
membership of the requested session are required, and joining is allowed only
during the booked time. The server makes a ZEGO Token04 using AES-GCM, without
putting the secret in JavaScript. The endpoint is not a public token issuer.

## Installation

1. Back up your project and keep your existing .env local and private.
2. Copy the supplied src/main/java tree into the same path in your backend
   project, replacing matching files and adding the new Java classes.
3. If using Flyway, follow the migration instructions below BEFORE copying the
   optional V4 SQL into src/main/resources/db/migration.
4. Set/check these **existing keys** in your backend .env (not the frontend).
   Replace placeholder values with the AppID and 32-byte ServerSecret from
   the same ZEGO project. Numbers must be plain decimal.

       ZEGO_APP_ID=YOUR_NUMERIC_APP_ID
       ZEGO_SERVER_SECRET=YOUR_SERVER_SECRET
       ZEGO_TOKEN_EXPIRATION_SECONDS=7200

   The patch supports these environment names, defaults to a 7200-second
   maximum and caps actual token lifetime to the session end time.
   No external zego.issuer-url or zego.issuer-key is needed. Keep the existing
   Spring config import of .env. In production keep credentials in protected
   environment/secret storage; never commit .env or distribute it in ZIPs.
   For full room/publish privilege enforcement, confirm that ZEGO has enabled
   token privilege validation for your project; contact ZEGO support if needed.
5. From the backend project root, stop the old process and rebuild/run:

       mvnw.cmd clean package -DskipTests
       mvnw.cmd spring-boot:run

   If your IDE has Maven installed, you can instead use Maven update project,
   clean, package, then run the Spring Boot application. Test again on 8081.
   (If no Maven wrapper exists, use mvn with Maven installed.)
6. Extract the accompanying updated frontend in a fresh folder. Start its
   Python server. Sign in separately as each role and test a NEW booking.

## Database / Flyway reconciliation

The uploaded backend includes two different migrations both numbered V2:
V2__create_session_feedback.sql and V2__mentor_availability.sql.
The existing V3__create_mentor_availability.sql may be already applied.
Duplicate Flyway versions prevent a Flyway-enabled startup. Do not drop
tables, delete history rows, change checksums, or blindly rename applied files.
Check the live database first in Supabase SQL Editor (if the history exists):

    SELECT version, script, success
    FROM public.flyway_schema_history
    ORDER BY installed_rank;

- If V2 feedback is already applied: keep that exact file, and remove the
  duplicate never-applied V2 availability file only if V3 is present
  (V3 creates the availability table). Keep applied V3 unchanged.
- If V2 availability is already applied: keep that exact file; rename ONLY
  the never-applied V2 feedback migration to the next unused version (e.g.
  V5 when V4 is used for the patch). Keep existing applied files unchanged.
- On a fresh database with no migrations applied: keep V2 feedback and V3
  availability, remove the redundant V2 availability file.
- If Flyway is disabled and the DB already exists with tables, apply only the
  supplied V4 SQL in the SQL editor if the mentor_availability table is
  present. Do not execute V1 against an existing schema. Review actual
  history before enabling Flyway.
- If migration history differs from these cases, reconcile it before starting
  the patched server. Use the next unused version for the new V4 SQL if
  version 4 is already applied for a different migration.

V4 adds created_at if missing and sets its database default. This fixes the
earlier "null value in column created_at" scheduling error. It does not delete
records. If the column was absent, old rows get the migration time because their
original creation times are unavailable. If the DB already has a default,
the statement is safe to reapply. The video feature itself requires no schema
migration on a current V1 schema.

## Session lifecycle

- Requesting a video token does not itself mark the session ACTIVE.
- /api/v1/meetings/{sessionId}/joined records authenticated client-reported
  SDK join (not a provider-signed attendance event); the first join sets ACTIVE.
- Leaving a video room locally does not end the DB session, so a user may
  rejoin during the scheduled window. End session calls the existing
  /api/v1/sessions/{id}/end endpoint; either active participant can end it.
- The other updated dashboard polls the authenticated state every five
  seconds. This is application-side cleanup, not provider-side forced removal.
- A 30-second scheduled job marks elapsed ACTIVE sessions ENDED and missed
  bookings/ringing calls MISSED, updates audit fields, and releases the existing
  busy-status database indexes. A ringing call explicitly cancelled is CANCELLED.
- A new booking is required for old expired sessions.

## End-to-end test

1. Student requests mentorship; mentor accepts it and publishes future availability.
2. Student books a window inside that availability. Both Upcoming lists must show
   the same session UUID. Wait until its start; join before its end.
3. Select the session, click Join video meeting or Join meeting, and complete the
   ZEGO preview. DevTools must show POST /api/v1/meetings/token returning HTTP 200,
   then POST /api/v1/meetings/{id}/joined returning HTTP 200.
4. Join from the other authenticated browser tab/profile. Test mic/camera,
   verify distinct identities in the same provider room, and optionally end
   the session for both participants. Check History and eligible feedback.
5. If it fails, capture the status and Response tab from the token/ joined
   request and the relevant backend log. Redact JWTs, ZEGO tokens and secrets.

Expected status: 400 invalid session DTO, 401 expired/missing JWT, 403
unauthorized participant, 404 session missing or outdated route, 409 before
start/after end/unavailable session, 503 invalid/unavailable ZEGO configuration.
The frontend shows these errors near the meeting actions.

## Verification and limitations

The changed Java source was compiled with Java 17 source/target options
against the project's extracted Spring dependencies; a standalone stub-based
smoke test in verification/ checks token framing/decryption, permissions,
JSON names, same room/distinct IDs, and authorization/time/state gates.
Frontend tests exercise mocked HTTP, SDK and DOM behavior. No real Supabase,
ZEGO account or live Windows backend was accessed. The project must be rebuilt
and provider token acceptance, camera/mic, status transitions and database
queries tested locally. JWT automatic refresh and provider-side room removal
are not included; dashboard state polling closes unauthorized meetings, so
if your login expires, sign in and rejoin before the booking ends.

Provider documentation:
https://www.zegocloud.com/docs/uikit/video-conference-kit-web/authentication-and-kit-token
https://www.zego.im/blog/3608.html
