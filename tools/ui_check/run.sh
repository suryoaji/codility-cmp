#!/usr/bin/env bash
# Runs the Flutter widget tests and React (Vitest) tests for the non-Compose
# versions of the UI component tasks. Same behaviour, same test ids.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
(cd "$here/flutter" && flutter pub get >/dev/null && flutter test)
(cd "$here/react" && { [ -d node_modules ] || npm install --no-audit --no-fund; } && npx vitest run)
