#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOY_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$DEPLOY_ROOT"

if [[ ! -f .env ]]; then
  cp .env.example .env
fi

mkdir -p data/redis/data
docker compose up -d

echo "Cluster deploy started. Open http://localhost/"
