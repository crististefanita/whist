#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/../.." && pwd)"
ios_root="$repo_root/ios"
j2objc_home="${1:-${J2OBJC_HOME:-}}"
if [[ -z "$j2objc_home" || ! -x "$j2objc_home/j2objc" ]]; then
  echo "J2OBJC_HOME must point to a built J2ObjC distribution." >&2
  exit 2
fi

generated="$ios_root/build/generated"
annotations="$ios_root/build/j2objc-annotations-3.1.jar"
mkdir -p "$generated" "$ios_root/build"
curl --fail --location --silent --show-error \
  "https://repo.maven.apache.org/maven2/com/google/j2objc/j2objc-annotations/3.1/j2objc-annotations-3.1.jar" \
  --output "$annotations"

staged_sources="$ios_root/build/java"
python3 -B "$ios_root/scripts/stage-java-sources.py" "$staged_sources"
java_sources=()
while IFS= read -r source; do
  java_sources+=("$source")
done < <(find "$staged_sources" -type f -name '*.java' | LC_ALL=C sort)
if [[ "${#java_sources[@]}" -eq 0 ]]; then
  echo "No shared Java sources were found." >&2
  exit 3
fi

"$j2objc_home/j2objc" \
  -source 17 \
  -encoding UTF-8 \
  -sourcepath "$staged_sources" \
  -classpath "$annotations" \
  -d "$generated" \
  "${java_sources[@]}"

if ! find "$generated" -type f -name 'WhistGameBridge.h' -print -quit | grep -q .; then
  echo "The translated bridge header was not generated." >&2
  exit 4
fi
test -f "$j2objc_home/lib/simulator/libjre_emul.a"
test -f "$j2objc_home/lib/iphone/libjre_emul.a"
echo "Translated ${#java_sources[@]} shared Java sources into $generated"
