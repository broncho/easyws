#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOY_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(cd "$DEPLOY_ROOT/../.." && pwd)"
EXAMPLES_ROOT="$REPO_ROOT/easyws-examples"

cd "$REPO_ROOT"
mvn -pl easyws-examples/easyws-server-example -am -DskipTests package

JAR="$(ls "$EXAMPLES_ROOT"/easyws-server-example/target/easyws-server-example-*.jar | grep -v '\.original$' | head -n 1)"
if [[ -z "${JAR}" ]]; then
  echo "Server JAR not found" >&2
  exit 1
fi

mkdir -p "$DEPLOY_ROOT/dist" "$DEPLOY_ROOT/client"
cp "$JAR" "$DEPLOY_ROOT/dist/easyws-server-example.jar"
cp "$EXAMPLES_ROOT/easyws-client-example/index.html" "$DEPLOY_ROOT/client/"
cp "$EXAMPLES_ROOT/easyws-client-example/easyws.js" "$DEPLOY_ROOT/client/"
cp "$EXAMPLES_ROOT/easyws-client-example/style.css" "$DEPLOY_ROOT/client/"

echo "Packaged server JAR and client static files into $DEPLOY_ROOT"
