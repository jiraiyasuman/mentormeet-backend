# Build the Java 17 / Spring Boot application from source.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Only approved source files are admitted by the Docker ignore files.
# A single COPY permits useful diagnostics even when src/ is missing.
COPY . .

RUN set -eu; \
    if [ ! -f pom.xml ]; then \
        echo "ERROR: pom.xml missing. Check Railway Root Directory and Git tracking." >&2; exit 1; \
    fi; \
    if [ ! -d src/main/java ] || [ -z "$(find src/main/java -type f -name '*.java' -print -quit)" ]; then \
        echo "ERROR: Java source missing. Commit src/ and check all Docker ignore files and Railway Root Directory." >&2; exit 1; \
    fi; \
    if [ ! -f src/main/resources/application.properties ]; then \
        echo "ERROR: application.properties missing from build context." >&2; exit 1; \
    fi; \
    echo "Build context verified: pom.xml, Java source and application.properties present."

RUN set -eu; \
    mvn -B -ntp -DskipTests clean package; \
    app_jar=""; \
    for candidate in target/*.jar; do \
        [ -f "$candidate" ] || continue; \
        if jar tf "$candidate" > /tmp/jar-entries.txt 2>/dev/null \
            && grep -q '^BOOT-INF/classes/' /tmp/jar-entries.txt \
            && grep -q '^BOOT-INF/lib/' /tmp/jar-entries.txt; then \
            if [ -n "$app_jar" ]; then \
                echo "ERROR: Multiple executable Spring Boot JARs found; select one explicitly." >&2; exit 1; \
            fi; \
            app_jar="$candidate"; \
        fi; \
    done; \
    if [ -z "$app_jar" ]; then \
        echo "ERROR: No executable Spring Boot JAR produced. Check spring-boot-maven-plugin." >&2; exit 1; \
    fi; \
    cp "$app_jar" /build/videocall-0.0.1-SNAPSHOT.jar; \
    echo "Executable Spring Boot JAR verified: $app_jar"; \
    rm -f /tmp/jar-entries.txt

# Runtime image: non-root Java 17, no Maven cache or source copied.
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 app \
    && useradd -u 10001 -g app -M -s /usr/sbin/nologin app \
    && install -d -m 0750 -o 10001 -g 10001 /app/logs

COPY --from=build --chown=10001:10001 /build/videocall-0.0.1-SNAPSHOT.jar /app/videocall-0.0.1-SNAPSHOT.jar
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=prod
ENV LOGGING_FILE_NAME=/tmp/mentor-meet-backend.log
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp"
EXPOSE 8081

# Railway probes /readyz on the public application listener; only health status is public.
# The management listener remains private.

# Railway sets PORT; retain SERVER_PORT and local 8081 fallbacks.
ENTRYPOINT ["sh", "-c", "exec java -jar /app/videocall-0.0.1-SNAPSHOT.jar --server.address=0.0.0.0 --server.port=${PORT:-${SERVER_PORT:-8081}}"]