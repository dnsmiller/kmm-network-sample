#!/bin/sh
set -eu
cd "$SRCROOT/.."
if [ -z "${JAVA_HOME:-}" ]; then
    for home in "$(/usr/libexec/java_home -F -v 21 2>/dev/null || true)" \
        /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
        /usr/local/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home; do
        if [ -x "$home/bin/java" ]; then
            export JAVA_HOME="$home"
            break
        fi
    done
fi
exec ./gradlew :shared:embedAndSignAppleFrameworkForXcode
