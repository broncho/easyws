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
cp "$EXAMPLES_ROOT/easyws-client-example/logo.png" "$DEPLOY_ROOT/client/"
cp "$EXAMPLES_ROOT/easyws-client-example/favicon.png" "$DEPLOY_ROOT/client/"

if ! command -v npm >/dev/null 2>&1; then
  echo "npm not found. Install Node.js 18 or later to build the documentation site." >&2
  exit 1
fi

cd "$REPO_ROOT/site"
if [[ -f package-lock.json ]]; then
  npm ci
else
  npm install
fi
npm run build

SITE_DIST="$REPO_ROOT/site/docs/.vuepress/dist"
if [[ ! -f "$SITE_DIST/index.html" ]]; then
  echo "Documentation site build output not found" >&2
  exit 1
fi

rm -rf "$DEPLOY_ROOT/site"
mkdir -p "$DEPLOY_ROOT/site"
cp -R "$SITE_DIST/." "$DEPLOY_ROOT/site/"

echo "Packaged server JAR, client static files and documentation site into $DEPLOY_ROOT"
