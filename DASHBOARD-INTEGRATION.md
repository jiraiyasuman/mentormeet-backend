# Dashboard integration update

Source-only project based on uploaded ZIP; original V1 migration preserved. No build output or Git metadata included. Maven was not installed in the editing environment; compilation, migration and integration tests remain required.

## Setup
- Run `mvn clean verify` locally with JDK 17 and Maven. Resolve any pre-existing compilation or configuration issues before deployment.
- Apply V2__dashboard.sql using Flyway. Development profile disables Flyway by default; enable it against a correctly initialized database or apply V2 manually after reviewing it. Do not re-run V1 on an existing schema.
- FRONTEND_URL=http://localhost:3000 (comma-separated exact origins supported).
- ZEGO_APP_ID, ZEGO_ISSUER_URL, ZEGO_ISSUER_KEY: configure a trusted internal token issuer implementing the official ZEGOCLOUD server SDK. The issuer itself is NOT included. Use HTTPS in production, keep the key server-side, and scope the generated token to the provided user and room with login/publish privileges and ttlSeconds. The adapter POSTs JSON {appID,userID,roomID,ttlSeconds} with Bearer issuer key and expects {token}. Without configuration the meeting endpoint returns 503. Do not use a public test-token generator.

## Workflow
1. Existing mentorship request and decision endpoints must establish ACTIVE mentorship.
2. Mentor POST /api/v1/mentor/availability with startTime/endTime (ISO UTC).
3. Student POST /api/v1/student/sessions with mentorId/startTime/endTime. Booking is immediately SCHEDULED, not a pending approval request. Duration 1–120 whole minutes.
4. Both users GET their role-specific sessions?status=upcoming. Use the server-issued roomID from the booking and the existing Join Meeting form during the booked interval. The frontend Start Meeting button generates a random UUID and will return 404; change it to select a booked room instead. No arbitrary room creation is permitted. The create flag is accepted for compatibility but does not create a room.
5. POST /api/v1/meetings/token returns the existing MeetingTokenResponseDto. First authorized token request marks a scheduled session ACTIVE; this does not prove media connection. Only the assigned mentor and student may receive tokens. SDK participant limit and room-scoped tokens are required; provider-side duplicate device enforcement is not implemented.
6. POST /api/v1/sessions/{id}/end to mark a session ENDED. Existing frontend leave action only disconnects media; wire an explicit End Session action to this API. Feedback is permitted only after ENDED and once per role.
7. Role-specific logout aliases revoke access JWT through existing blacklist; refresh-family revocation remains separate via existing auth token revoke endpoint.

## Limitations
- No availability editing/deletion, booking cancellation UI, automated expiry transition, meeting webhooks, automatic refresh, or new mentorship approval UI.
- New dashboard list queries capped at 100; pagination is a future enhancement. JDBC used for dashboard projections and two new tables, existing JPA entities reused for sessions. Booking and immediate call use account row locks; other legacy write paths and concurrent account/mentorship changes require integration testing.
- No live database, Redis, ZEGOCLOUD or Maven verification. Review existing configuration for credentials before sharing/deployment. Existing unrelated source code retained.
