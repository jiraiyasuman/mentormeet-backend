# MentorMeet — Railway deployment repair

Target backend: https://mentormeet-backend-production.up.railway.app

Trusted production frontend: https://mentormeet-frontend-three.vercel.app

## Diagnosis

On 28 December 2026 the deployed Railway URL returned HTTP 502 "Application failed to respond" for GET /, GET /actuator/health, and the OPTIONS preflight for POST /api/v1/mentor/login with the Vercel origin. The Railway fallback response did not reach Spring Security. The original CorsConfig already included the correct production origin, and the source already used PORT with an 8081 fallback. Do not change the frontend URL again.

Source review found the following deployment hazards:
- The Docker runtime is non-root, but the default application log path was relative to /app/logs, which was not created with the application user's ownership. A failure to initialize logging can prevent startup.
- Actuator binds a separate loopback management port (9091), so /actuator/health on the public application port was not a valid availability test.
- No dedicated prod properties existed. The dev profile forces local Redis and is unsuitable for Railway.
- The CorsConfig hard-coded origins and ignored app.cors.allowed-origins; reset emails could point to localhost.
- The original .env and env contained conflicting local settings and private credentials. Docker correctly excluded them, so Railway requires its own runtime variables.

These are concrete configuration risks, not confirmation that any one is the exact currently deployed startup failure. Railway deployment logs remain necessary to diagnose any remaining startup error.

## Changes in this version

- Docker builds a fresh executable Java 17 Spring Boot JAR from source, defaults to the prod profile, uses a writable /tmp log file, creates an owned log directory, and preserves the existing PORT / SERVER_PORT / 8081 precedence.
- railway.json configures Dockerfile build and a 180-second /readyz health check on the public port.
- Actuator still listens privately on 9091, with /livez and /readyz mirrored onto the main application port. Readiness checks application readiness, Supabase PostgreSQL, and Redis. Production probes hide component details.
- A single CORS bean uses CORS_ALLOWED_ORIGINS, with the exact Vercel hostname as the production default. Local 3000 and 5500 origins are supported through the dev/default profile or an explicit allowlist. Wildcards and non-local HTTP origins are rejected.
- The single shared security filter chain permits preflights, the existing auth/recovery routes, and health routes. Normal JWT-protected endpoints, separate mentor/student providers, JWT expiry, Redis blacklist, refresh tokens, and business services are otherwise unchanged.
- The production reset link points to Vercel through FRONTEND_URL; Gmail API remains unchanged.
- Redis host, port, username, password, and SSL settings remain supported. Alternatively set Spring Boot’s native SPRING_DATA_REDIS_URL to a valid redis:// or rediss:// connection string. Omit that variable entirely if using individual settings; do not define an empty URL.
- Maven wrapper points to the verified Maven 3.9.9 distribution.
- No original credential files, Git history, logs, or compiled build artifacts are included. Use the sanitized templates; do not copy secrets into the repository.

## 1. Deploy on Railway

1. Extract the source ZIP into a separate folder. Copy the contents of backend-mentor-meet into the existing backend Git working tree, preserving the repository's .git directory. Review the changes with git diff. Do not restore old .env / env files into source control.
2. In Railway, select the **mentormeet-backend** service (not the Education CRM or frontend service). Set Root Directory to the path containing pom.xml, Dockerfile, src and railway.json.
3. Select the Dockerfile builder. Clear a stale custom Start Command that might launch an old JAR or override the port.
4. Set the public networking target port to **8081**. Set PORT=8081; server.address is already 0.0.0.0. Other Railway services can also use 8081 because each has its own container.
5. In Variables, configure the values in railway.env.example. Do not use placeholder credentials. Keep the current database migration setting if the database is already initialized; investigate Flyway history rather than disabling validation or using ddl-auto=create/update.
6. Set the health check path to /readyz and timeout to 180 seconds (railway.json includes both). Management port 9091 is private; never point public domain routing at port 9091.
7. Commit and push source changes. Railway builds a new JAR in the Docker build stage.

Minimum deployment values (non-secret):

```properties
PORT=8081
SERVER_PORT=8081
SPRING_PROFILES_ACTIVE=prod
APP_ENVIRONMENT=production
FRONTEND_URL=https://mentormeet-frontend-three.vercel.app
CORS_ALLOWED_ORIGINS=https://mentormeet-frontend-three.vercel.app
MANAGEMENT_PORT=9091
MANAGEMENT_ADDRESS=127.0.0.1
LOGGING_FILE_NAME=/tmp/mentor-meet-backend.log
TRACING_ENABLED=false
```

In addition, restore the existing valid SUPABASE_DB_URL, SUPABASE_DB_USERNAME, SUPABASE_DB_PASSWORD and JWT_SECRET (standard Base64 for at least 32 bytes), plus Redis credentials/URI. For a Supabase JDBC URL, use a reachable pooler endpoint appropriate to your plan and the database user, TLS settings, and certificate configuration that work for your deployment. For Redis, the dev-only localhost settings cannot reach a remote Railway or external Redis instance. Set SPRING_DATA_REDIS_URL only when using an actual URL (redis:// for an appropriate private non-TLS service or rediss:// when TLS is required). Otherwise omit it entirely and set REDIS_HOST, REDIS_PORT, REDIS_USERNAME, REDIS_PASSWORD and REDIS_SSL_ENABLED. Configure Gmail OAuth2 and ZEGOCLOUD values if using password recovery and meeting tokens. Enable tracing only if an actual collector is reachable.

For local testing of the Railway backend from a frontend on port 5500, explicitly add local origins to the production allowlist as a comma-separated value:

```properties
CORS_ALLOWED_ORIGINS=https://mentormeet-frontend-three.vercel.app,http://localhost:5500,http://127.0.0.1:5500
```

For the local backend, copy .env.example to .env and insert your own values. The dev profile uses local Redis (port 6379); unset SPRING_DATA_REDIS_URL when using that profile. Use the prod profile with valid remote Redis variables when testing the production runtime. Never check a populated .env into Git.

## 2. Build locally (Windows PowerShell)

With JDK 17 installed, from the project root:

```powershell
.\mvnw.cmd -Dtest=CorsAndSecurityTest,RailwayProbeTest clean package
```

Maven builds target/videocall-0.0.1-SNAPSHOT.jar. The focused tests do not require production credentials. Other existing integration tests require disposable dependencies; see ci/verify.sh. Use those for full integration testing rather than connecting to production.

For source-based Railway Docker builds there is no need to commit target/ or upload the JAR. Railway compiles from pom.xml and src.

## 3. Validate the redeployment

In PowerShell:

```powershell
curl.exe -i "https://mentormeet-backend-production.up.railway.app/livez"
curl.exe -i "https://mentormeet-backend-production.up.railway.app/readyz"
curl.exe -i -X OPTIONS "https://mentormeet-backend-production.up.railway.app/api/v1/mentor/login" -H "Origin: https://mentormeet-frontend-three.vercel.app" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: content-type"
curl.exe -i -X OPTIONS "https://mentormeet-backend-production.up.railway.app/api/v1/student/login" -H "Origin: https://mentormeet-frontend-three.vercel.app" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: content-type"
```

Expected: /livez and /readyz return HTTP 200 with a status of UP; the OPTIONS requests return a success status with Access-Control-Allow-Origin matching Vercel. If /livez is UP but /readyz is DOWN/503, inspect PostgreSQL/Redis connectivity. If the URL still returns Railway's 502 fallback for all requests, check the latest deployment logs and public target port first. Look for failed startup, invalid JWT secret, missing environment variables, Flyway errors, datasource TLS/authentication errors, Redis failures, or out-of-memory termination. A browser may report a CORS error on a Railway fallback response even when Spring's CORS allowlist is correct.

After preflight succeeds, use the existing Vercel login forms with your own credentials. No frontend URL change or WebSocket change is needed.

Monitoring: retain the private Actuator listener on 9091. Prometheus/Grafana/OTel configuration is not made public by this change. A scraper must have a suitable private route and authentication; do not expose /actuator/prometheus publicly just for debugging.

## 4. Credential hygiene

The input archive contained populated secret files and large Git history. If it has been shared beyond your private account, revoke the shared link and rotate exposed database, Redis, JWT, Gmail OAuth and ZEGOCLOUD credentials as appropriate. Rotating the JWT signing key invalidates previously signed access tokens. The source delivery intentionally excludes secret files; keep real values in Railway Variables or a private local .env.
