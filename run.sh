#!/usr/bin/env bash
# Build (if needed) and launch the Forge desktop client.
#
# Usage: ./run.sh [options] [-- forge args...]
#   -b, --build    Force a rebuild before launching
#   -c, --clean    Do a clean rebuild before launching
#   -n, --no-build Never build; just launch the existing jar
#   -t, --tests    Run tests during the build (skipped by default)
#   -h, --help     Show this help
#
# Environment:
#   FORGE_XMX      Max heap size (default: 4096m)
#   JAVA_OPTS      Extra JVM options

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TARGET="$ROOT/forge-gui-desktop/target"

build=auto
clean=0
skip_tests=1
forge_args=()

usage() { sed -n '2,14p' "$0" | sed 's/^# \{0,1\}//'; }

while [[ $# -gt 0 ]]; do
    case "$1" in
        -b|--build)    build=yes ;;
        -c|--clean)    build=yes; clean=1 ;;
        -n|--no-build) build=no ;;
        -t|--tests)    skip_tests=0 ;;
        -h|--help)     usage; exit 0 ;;
        --)            shift; forge_args+=("$@"); break ;;
        *)             forge_args+=("$1") ;;
    esac
    shift
done

die() { echo "error: $*" >&2; exit 1; }

command -v java >/dev/null || die "java not found; install Java 17 or later"
java_major="$(java -version 2>&1 | sed -nE 's/.*version "([0-9]+).*/\1/p' | head -1)"
[[ -n "$java_major" && "$java_major" -ge 17 ]] || die "Java 17 or later is required (found: ${java_major:-unknown})"

find_jar() {
    ls -t "$TARGET"/forge-gui-desktop-*-jar-with-dependencies.jar 2>/dev/null | head -1 || true
}

jar="$(find_jar)"

# In auto mode, rebuild when the jar is missing or any desktop-relevant source/pom is newer.
if [[ "$build" == auto ]]; then
    if [[ -z "$jar" ]]; then
        echo "No built jar found; building..."
        build=yes
    elif [[ -n "$(find "$ROOT/pom.xml" \
            "$ROOT"/forge-{core,game,ai,gui,gui-desktop}/pom.xml \
            "$ROOT"/forge-{core,game,ai,gui,gui-desktop}/src \
            -newer "$jar" -type f -print -quit 2>/dev/null)" ]]; then
        echo "Sources changed since last build; rebuilding..."
        build=yes
    fi
fi

if [[ "$build" == yes ]]; then
    command -v mvn >/dev/null || die "mvn not found; install Maven to build"
    goals=(package)
    [[ $clean -eq 1 ]] && goals=(clean package)
    mvn_args=(-pl forge-gui-desktop -am)
    [[ $skip_tests -eq 1 ]] && mvn_args+=(-DskipTests)
    (cd "$ROOT" && mvn "${mvn_args[@]}" "${goals[@]}")
    jar="$(find_jar)"
fi

[[ -n "$jar" ]] || die "no jar in $TARGET; run without --no-build"

# The packaged build resolves assets relative to the working directory,
# so launch from forge-gui/ where the res/ folder lives.
cd "$ROOT/forge-gui"
# shellcheck disable=SC2086
exec java -Xmx"${FORGE_XMX:-4096m}" \
    -Dio.netty.tryReflectionSetAccessible=true \
    -Dfile.encoding=UTF-8 \
    ${JAVA_OPTS:-} \
    -jar "$jar" "${forge_args[@]}"
