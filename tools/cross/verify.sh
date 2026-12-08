#!/usr/bin/env bash
# Cross-checks the Dart and JavaScript solutions against the Kotlin ones.
# 1. Kotlin exports sample + random inputs with its answers (CrossLanguageExport test).
# 2. Every Dart / JS solution must produce identical output for every case.
set -euo pipefail
cd "$(dirname "$0")/../.."
./gradlew -q :composeApp:desktopTest --tests '*CrossLanguageExport*'
CASES=composeApp/build/cross-lang/cases.json
python3 tools/cross/gen_dart_runner.py "$CASES"
dart run tools/cross/.generated/run_dart.dart "$CASES"
node tools/cross/run_js.mjs "$CASES"
