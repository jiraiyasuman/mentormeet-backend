#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")"
exec 9>.deploy.lock
flock -n 9
image=${1:?image digest required}
[[ "$image" =~ ^[a-zA-Z0-9./:_-]+@sha256:[a-f0-9]{64}$ ]]
previous=$(cat current-image 2>/dev/null || true)
# Explicit image environment; never source runtime secrets as shell code.
apply() { IMAGE="$1" docker compose -f compose.yaml up -d --wait --wait-timeout 240; }
IMAGE="$image" docker compose -f compose.yaml pull
if apply "$image"; then
  printf '%s\n' "$image" > current-image.tmp
  mv current-image.tmp current-image
else
  echo 'Deployment failed; attempting application rollback' >&2
  if [[ -n "$previous" ]]; then apply "$previous" || echo 'Rollback failed: operator intervention required' >&2; else IMAGE="$image" docker compose -f compose.yaml down; fi
  exit 1
fi
