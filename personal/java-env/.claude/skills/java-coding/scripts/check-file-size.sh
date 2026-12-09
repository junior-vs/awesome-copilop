#!/usr/bin/env bash
# Lists Java files above the line limit (default 200). Exit 1 when any file exceeds it.
# Usage: check-file-size.sh [source-root] [limit]
set -euo pipefail

root="${1:-src/main/java}"
limit="${2:-200}"

over=$(find "$root" -type f -name '*.java' -print0 \
  | xargs -0 -r wc -l \
  | awk -v limit="$limit" '$2 != "total" && $1 > limit { printf "%6d  %s\n", $1, $2 }' \
  | sort -rn || true)

if [ -n "$over" ]; then
  echo "Files above $limit lines:"
  echo "$over"
  exit 1
fi
echo "OK: no Java file above $limit lines under $root"
