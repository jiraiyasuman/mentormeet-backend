# MentorMeet complete corrected backend source

This archive is the entire source project from backend-mentor-meet(8).zip,
including the complete Java classes, Maven POM, resources, SQL migrations,
deployment examples, and smoke test source. It incorporates the prior booking/
video fix and additional session-refresh fixes. It intentionally excludes
the original .env, env, git history, IDE state, logs, target binaries and user
credentials. Copy your existing working .env into the extracted project.
Do not replace the real values with placeholders. .env.example is for reference.

## Install on Windows

1. Stop the running backend. Back up your original project, especially the
   private .env. Extract this archive to a new folder.
2. Copy your original .env file into backend-mentor-meet/ (next to pom.xml).
   Check ZEGO_APP_ID and ZEGO_SERVER_SECRET are from the same project. Set
   ZEGO_TOKEN_EXPIRATION_SECONDS=7200 if your meeting may last two hours.
   Configuration now reads app.zego.* as declared in application.properties.
3. Reconcile the DB migrations (below). Do not edit applied migrations.
4. Open this Maven project in Eclipse/STS. Use Maven > Update Project, clean
   and run as Spring Boot App, or in CMD from the backend root:

       mvnw.cmd clean package -DskipTests
       mvnw.cmd spring-boot:run

   Maven must be able to download any missing dependencies. The separate
   terminal can run the new frontend on its port 3000.

## Flyway: IMPORTANT FOR AN EXISTING SUPABASE DATABASE

The supplied source had two V2 migrations. This archive uses V2 feedback,
V3 availability and V4 created_at default for fresh databases. The unmodified
alternative V2 availability is kept OUTSIDE the migration location in
migration-alternatives/. Do not add it to active migrations blindly.

If Flyway history exists, examine it before starting:

    SELECT version, script, success
    FROM public.flyway_schema_history
    ORDER BY installed_rank;

- For existing V2 feedback and V3 availability, the main archive layout is
  compatible. V4 sets created_at default; no changes to the earlier SQL.
- If V2 availability was the migration actually applied, restore this original
  file from migration-alternatives/ into src/main/resources/db/migration,
  and rename ONLY the never-applied feedback V2 to the next unused version,
  for example V5. Keep V3 unchanged if already applied. If V4 is already
  occupied by another migration, choose another unused number.
- For an existing database managed manually (Flyway disabled), preserve that
  working setup; apply V4 SQL only if the availability table exists. Do not
  rerun V1 on existing tables or enable Flyway without reconciling history.
- For a fresh database, use the default active migration tree.
- Always preserve applied scripts and their checksums. Never delete or
  manipulate migration history to force startup.

The video and refresh changes require no new database tables. Existing
bookings and users remain intact. V4 fills the older availability-column
default only. See MEETING-PATCH.md for the original video API and lifecycle
details (the newer refresh behavior below supersedes its old limitation).

## Corrected functionality

- /api/v1/meetings/token accepts {"sessionId":"UUID"}.
  Provider room and distinct role-scoped IDs are generated from that session.
  The provider secret stays in Spring Boot.
- /api/v1/meetings/{id}/joined reports authenticated client-side SDK join.
  /api/v1/meetings/{id}/state allows both authorized dashboards to poll state.
- /api/v1/sessions/{id}/end ends the active booked meeting; local Leave does
  not end it. A scheduler transitions expired sessions and releases busy slots.
- /api/v1/auth/tokens/refresh and /api/v1/auth/tokens/revoke no longer require
  an unexpired access JWT. They are authenticated by the existing opaque
  43-character refresh token, with validation, hash lookup, locking,
  rotation and reuse detection in RefreshTokenServiceImpl.
- All other endpoints remain authenticated as previously configured, except
  the existing registration, login and password-recovery permissions.
- Updated frontend stores both access and refresh tokens for both roles.
  Requests refresh near access expiry with one in-flight rotation per tab.
  No retry after ambiguous refresh failure; sign in again in that case.
  Logout revokes the available refresh-token family and blacklists the
  current access token. Browser tab storage avoids mentor/student login mix.

## Verification and scope

Modified Java sources compile using Java 17 source/target flags against
the uploaded application's extracted dependencies and compiled unchanged
classes. verification/MeetingContractSmoke.java passed an offline stub
contract/crypto test. The full clean Maven build and live Supabase, Redis,
MongoDB, ZEGO call, camera/mic and actual refresh rotation were not run here.
The frontend has three passing mock-flow tests. Production ZEGO room
privilege enforcement must be enabled on the provider side; its SDK callback
is not a signed attendance webhook. Expiry and remote-end cleanup are
application-side controls.

Known unrelated limitation: the uploaded backend has reset-password consume
controllers but no mapped forgot-password initiation endpoints, and SMTP
delivery is not configured/tested here. The frontend missing recovery assets
were restored, but password-reset email initiation is outside the completed
booking/video/session-authentication fixes. Existing recovery endpoint
implementation and SMTP configuration would need separate work.

The two earlier V2 files were not identical; no live Flyway history was accessed.
The complete source is based on the last uploaded archives, not unuploaded
changes in your IDE or live deployment.
