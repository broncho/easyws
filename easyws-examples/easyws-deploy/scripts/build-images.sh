#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOY_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$DEPLOY_ROOT"

if [[ ! -f dist/easyws-server-example.jar ]]; then
  echo "Missing dist/easyws-server-example.jar. Run package.sh first." >&2
  exit 1
fi
if [[ ! -f client/index.html ]]; then
  echo "Missing client static files. Run package.sh first." >&2
  exit 1
fi
if [[ ! -f site/index.html ]]; then
  echo "Missing documentation site files. Run package.sh first." >&2
  exit 1
fi

docker build -f docker/server/Dockerfile -t easyws-server-example:local .
docker build -f docker/nginx/Dockerfile -t easyws-nginx:local .

echo "Built easyws-server-example:local and easyws-nginx:local"
