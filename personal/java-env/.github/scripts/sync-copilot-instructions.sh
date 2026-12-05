#!/usr/bin/env bash
# Copies the Java rules from .claude/rules to the file layout GitHub Copilot reads.
set -euo pipefail
src=".claude/rules"
dst=".github/instructions"
mkdir -p "$dst"
for f in "$src"/java-*.md; do
  cp "$f" "$dst/$(basename "${f%.md}").instructions.md"
done
echo "Copilot instructions synced to $dst"
