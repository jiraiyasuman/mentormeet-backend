cat > Dockerfile <<'EOF'
# Stage 1: Build Spring Boot application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml .
COPY src/ ./src/

RUN mvn -B -ntp -DskipTests clean package \
    && cp target/videocall-0.0.1-SNAPSHOT.jar /build/videocall-0.0.1-SNAPSHOT.jar

# Stage 2: Production runtime
FROM eclipse-temurin:17-jre-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 app \
    && useradd -u 10001 -g app -M -s /usr/sbin/nologin app

WORKDIR /app

COPY --from=build --chown=10001:10001 /build/app.jar /app/app.jar

USER 10001:10001

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp"

EXPOSE 8081

HEALTHCHECK --interval=20s --timeout=5s --start-period=90s --retries=5 \
    CMD curl -fsS "http://127.0.0.1:${MANAGEMENT_PORT:-9091}/actuator/health/readiness" || exit 1

ENTRYPOINT ["sh", "-c", "exec java -jar /app/videocall-0.0.1-SNAPSHOT.jar --server.address=0.0.0.0 --server.port=${PORT:-${SERVER_PORT:-8081}}"]
