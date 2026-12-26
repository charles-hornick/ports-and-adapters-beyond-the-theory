#!/usr/bin/env bash
# Stop hook: Claude cannot finish while `mvn verify` is red.
# Exit 2 sends Claude back to work, with stderr as the reason.
# The build is skipped when nothing it depends on changed since the last green run.
set -uo pipefail

cd "${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel)}" || exit 1

stamp="$(git rev-parse --absolute-git-dir)/last-green-verify"
log="$(mktemp)"
trap 'rm -f "$log"' EXIT

# Content of every file the build reads, tracked or not, committed or not.
fingerprint() {
  git ls-files -z --cached --others --exclude-standard -- '*pom.xml' '*/src/*' |
    while IFS= read -r -d '' file; do
      if [[ -f "$file" ]]; then
        printf '%s %s\n' "$(git hash-object -- "$file")" "$file"
      fi
    done | git hash-object --stdin
}

current="$(fingerprint)"
if [[ -f "$stamp" && "$(<"$stamp")" == "$current" ]]; then
  exit 0
fi

if mvn -B -ntp verify >"$log" 2>&1; then
  printf '%s' "$current" >"$stamp"
  exit 0
fi

# Keep stdout non-empty: with an empty stdout, Claude Code treats exit 2 as a broken
# hook, and does not block, when stderr happens to contain "No such file".
echo "mvn verify failed"
{
  echo "mvn verify is red. Fix the cause; do not weaken, skip or delete a test to get it green."
  grep -E '^\[ERROR\]|BUILD FAILURE|command not found' "$log" | head -n 60
} >&2
exit 2
