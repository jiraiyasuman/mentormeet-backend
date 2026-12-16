#!/usr/bin/env bash
set -Eeuo pipefail
# Disposable dependencies, never production credentials.
net="mentor-ci-$(openssl rand -hex 8)"
cleanup() { docker rm -f "$net-pg" "$net-mongo" "$net-redis" >/dev/null 2>&1 || true; }
trap cleanup EXIT
for spec in 'pg postgres:16 5432' 'mongo mongo:7 27017' 'redis redis:7 6379'; do
 read -r name image port <<< "$spec"
 args=(); if [[ $name == pg ]]; then args=(-e POSTGRES_PASSWORD=ci-only -e POSTGRES_DB=mentor); fi
 docker run -d --name "$net-$name" -p "127.0.0.1::$port" "${args[@]}" "$image" >/dev/null
done
port() { docker port "$net-$1" "$2/tcp" | head -1 | cut -d: -f2; }
for i in {1..60}; do
 if docker exec "$net-pg" pg_isready -U postgres -d mentor && docker exec "$net-mongo" mongosh --quiet --eval 'db.adminCommand({ping:1}).ok' && docker exec "$net-redis" redis-cli ping; then break; fi
 [[ $i != 60 ]] || exit 1; sleep 2
done
export SUPABASE_DB_URL="jdbc:postgresql://127.0.0.1:$(port pg 5432)/mentor" SUPABASE_DB_USERNAME=postgres SUPABASE_DB_PASSWORD=ci-only
export MONGODB_URI="mongodb://127.0.0.1:$(port mongo 27017)/mentor" REDIS_HOST=127.0.0.1 REDIS_PORT="$(port redis 6379)" JWT_SECRET="$(openssl rand -base64 32)"
export SPRING_PROFILES_ACTIVE=prod JPA_DDL_AUTO=validate FLYWAY_ENABLED=true
mvn -B -ntp clean verify
