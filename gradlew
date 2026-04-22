#!/bin/bash

# Gradle wrapper script for Unix
# This script automatically downloads and runs Gradle

if [ -z "$GRADLE_HOME" ]; then
    GRADLE_HOME="$HOME/.gradle/wrapper/dists"
fi

GRADLE_VERSION="8.6"
GRADLE_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip"
GRADLE_DIR="$GRADLE_HOME/gradle-${GRADLE_VERSION}"
GRADLE_BIN="$GRADLE_DIR/gradle-${GRADLE_VERSION}/bin/gradle"

if [ ! -f "$GRADLE_BIN" ]; then
    echo "Downloading Gradle ${GRADLE_VERSION}..."
    mkdir -p "$GRADLE_HOME"
    curl -L "$GRADLE_URL" -o "$GRADLE_HOME/gradle-${GRADLE_VERSION}.zip"
    unzip -q "$GRADLE_HOME/gradle-${GRADLE_VERSION}.zip" -d "$GRADLE_HOME"
    rm "$GRADLE_HOME/gradle-${GRADLE_VERSION}.zip"
fi

exec "$GRADLE_BIN" "$@"
