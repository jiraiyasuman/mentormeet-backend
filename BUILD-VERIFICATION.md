# Build verification

Validated 28 December 2026 using Eclipse Temurin JDK 17 and Maven 3.9.9.

```text
mvn -Dtest=CorsAndSecurityTest,RailwayProbeTest clean package

Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The executable Spring Boot JAR was generated locally using the updated sources. It is intentionally excluded from this source archive; Railway's Dockerfile rebuilds it from source.

Checks performed:

- All 164 original Java production source files compiled.
- Six focused tests exercised the real shared Spring Security filter chain and CORS configuration, with stub login handlers to avoid real credentials.
- One integration test started actual Tomcat application and separate management listeners under the production profile, using test-only health contributors. The public /livez and /readyz probes returned HTTP 200; when the test Redis health contributor became unhealthy, /readyz returned 503 while /livez stayed HTTP 200.
- Java 17 Spring Boot executable JAR packaging succeeded.
- railway.json validated against the official Railway JSON schema.
- The source ZIP was checked for integrity and for the presence of the expected Java source, resources, Maven wrapper, Dockerfile, and Railway config.

Limitations: this is not a full production authentication or database integration test. No real Supabase, Redis, Gmail, login credentials or Railway variables were used for testing. Full integration tests require isolated dependencies, and the live Railway service was not redeployed by these checks. The compiler emitted existing Lombok and MapStruct warnings, but did not fail the build.
