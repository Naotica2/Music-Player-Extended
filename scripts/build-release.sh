#!/usr/bin/env bash
# Builds release JARs for every Minecraft version into build/release/.
# Requires a Java 21+ JVM for Gradle (Loom/Stonecutter requirement).
# Override the JDK with: JAVA_HOME=~/.jdks/jdk-25.0.5.1+2 ./scripts/build-release.sh
set -euo pipefail

cd "$(dirname "$0")/.."

# Try to pick up a local JDK 25 if JAVA_HOME is not already usable.
if [ -z "${JAVA_HOME:-}" ] || ! "$JAVA_HOME/bin/java" -version >/dev/null 2>&1; then
	for candidate in "$HOME/.jdks/jdk-25.0.5.1+2" "$HOME/.jdks/jdk-21.0.13.1+2" /usr/lib/jvm/java-25-openjdk /usr/lib/jvm/java-21-openjdk; do
		if [ -x "$candidate/bin/java" ]; then
			export JAVA_HOME="$candidate"
			break
		fi
	done
fi

if [ -z "${JAVA_HOME:-}" ]; then
	echo "error: no Java 21+ JDK found. Set JAVA_HOME to a JDK 21 or 25 installation." >&2
	exit 1
fi

echo "Using JAVA_HOME=$JAVA_HOME"
./gradlew buildAndCollect --no-daemon -Dorg.gradle.jvmargs=-Xmx4G "$@"

echo
echo "Release JARs:"
ls -1 build/release/*.jar