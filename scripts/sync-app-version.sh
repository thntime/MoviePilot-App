#!/usr/bin/env bash
# 上游同步后补齐我们自己的四段版本号。
#
# VERSION 是单一事实源：上游给三段，我们补第四段（.1）；随后交给仓库自带的
# tools/sync-version.py 把 gradle.properties、app.json5、project.yml、project.pbxproj
# 与 Rust Cargo.toml 的版本字段一次性同步，避免另写一套重复的同步逻辑。
# 用法：bash scripts/sync-app-version.sh [仓库根目录]，可重复执行。
set -euo pipefail

root="${1:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)}"

raw="$(tr -d '[:space:]' < "$root/VERSION")"
base="$(printf '%s' "$raw" | cut -d. -f1-3)"
printf '%s.1\n' "$base" > "$root/VERSION"

if [ -n "${PYTHON:-}" ]; then
  python_bin="$PYTHON"
elif command -v python3 >/dev/null 2>&1; then
  python_bin=python3
else
  python_bin=python
fi
"$python_bin" "$root/tools/sync-version.py"
printf 'VERSION=%s BUILD_NUMBER=%s\n' "$(tr -d '[:space:]' < "$root/VERSION")" "$(tr -d '[:space:]' < "$root/BUILD_NUMBER")"
