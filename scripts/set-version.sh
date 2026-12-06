#!/usr/bin/env bash
set -euo pipefail

usage() {
	echo "Usage: $0 <major.minor.patch>" >&2
	exit 1
}

[ $# -eq 1 ] || usage
NEW_VERSION="$1"
[[ "$NEW_VERSION" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]] || usage

MAJOR="${BASH_REMATCH[1]}"
MINOR="${BASH_REMATCH[2]}"
PATCH="${BASH_REMATCH[3]}"
VERSION_CODE=$((10#$MAJOR * 10000 + 10#$MINOR * 100 + 10#$PATCH))

cd "$(dirname "$0")/.."

ROOT_POM="pom.xml"
APP_POM="app/pom.xml"
MANIFEST="app/src/main/AndroidManifest.xml"
CHANGELOG="CHANGELOG"
FILES=("$ROOT_POM" "$APP_POM" "$MANIFEST")

die() {
	echo "Error: $*" >&2
	exit 1
}

for f in "${FILES[@]}" "$CHANGELOG"; do
	[ -f "$f" ] || die "$f not found"
	if grep -qE '^(<{7}|={7}|>{7})( |$)' "$f"; then
		die "$f contains merge conflict markers"
	fi
done

[ "$(head -n 1 "$CHANGELOG")" = "$NEW_VERSION" ] || die "$CHANGELOG must start with a $NEW_VERSION entry (first line: $NEW_VERSION)"

[ -z "$(git status --porcelain)" ] || die "working tree is not clean"

CURRENT_VERSION="$(sed -n '/<artifactId>vweather-parent<\/artifactId>/{n;s|.*<version>\([^<]*\)</version>.*|\1|p;q}' "$ROOT_POM")"
[ "$CURRENT_VERSION" != "$NEW_VERSION" ] || die "version is already $NEW_VERSION"

echo "Updating version $CURRENT_VERSION -> $NEW_VERSION (versionCode $VERSION_CODE)"

sed -i "/<artifactId>vweather-parent<\/artifactId>/{n;s|<version>[^<]*</version>|<version>$NEW_VERSION</version>|}" "$ROOT_POM" "$APP_POM"

sed -i \
	-e "s|android:versionName=\"[^\"]*\"|android:versionName=\"$NEW_VERSION\"|" \
	-e "s|android:versionCode=\"[^\"]*\"|android:versionCode=\"$VERSION_CODE\"|" \
	"$MANIFEST"

check_changes() {
	local file="$1" expected="$2" actual
	actual="$(git diff --numstat -- "$file" | cut -f1)"
	actual="${actual:-0}"
	if [ "$actual" -ne "$expected" ]; then
		git checkout -- "${FILES[@]}"
		die "$file: expected $expected changed lines, got $actual (changes reverted)"
	fi
}

check_changes "$ROOT_POM" 1
check_changes "$APP_POM" 1
check_changes "$MANIFEST" 2

git --no-pager diff --stat -- "${FILES[@]}"

git add -- "${FILES[@]}"
git commit -m "$NEW_VERSION"
git push origin HEAD

echo "Version $NEW_VERSION committed and pushed"
