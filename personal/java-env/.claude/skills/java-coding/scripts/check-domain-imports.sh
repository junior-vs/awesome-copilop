#!/usr/bin/env bash
# Fails when classes in a `domain` package import infrastructure or framework types.
# Usage: check-domain-imports.sh [source-root]   (default: src/main/java)
# Extra forbidden prefixes: INFRA_PACKAGES='com\.acme\.infra|com\.acme\.web'
set -euo pipefail

root="${1:-src/main/java}"
forbidden='jakarta\.persistence|javax\.persistence|jakarta\.ws\.rs|jakarta\.inject|jakarta\.enterprise|jakarta\.transaction|io\.quarkus|org\.springframework|org\.hibernate|java\.sql|javax\.sql|com\.fasterxml|org\.slf4j'
[ -n "${INFRA_PACKAGES:-}" ] && forbidden="$forbidden|$INFRA_PACKAGES"

violations=$(find "$root" -type f -name '*.java' -path '*/domain/*' -print0 \
  | xargs -0 -r grep -nHE "^import (static )?($forbidden)" || true)

if [ -n "$violations" ]; then
  echo "Domain classes importing infrastructure:"
  echo "$violations"
  exit 1
fi
echo "OK: no infrastructure imports in domain packages under $root"
