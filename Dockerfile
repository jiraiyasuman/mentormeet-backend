FROM eclipse-temurin:17-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl ca-certificates && rm -rf /var/lib/apt/lists/* && groupadd -g 10001 app && useradd -u 10001 -g app -M -s /usr/sbin/nologin app
WORKDIR /app
COPY --chown=10001:10001 target/videocall-0.0.1-SNAPSHOT.jar /app/videocall-0.0.1-SNAPSHOT.jar
USER 10001:10001
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp"
EXPOSE 8081
HEALTHCHECK --interval=20s --timeout=5s --start-period=90s --retries=5 CMD curl -fsS http://127.0.0.1:9091/actuator/health/readiness || exit 1
ENTRYPOINT ["java","-jar","/app/videocall-0.0.1-SNAPSHOT.jar"]
