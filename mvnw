#!/bin/sh
# Maven Wrapper — downloads Maven automatically if not installed.
# https://github.com/apache/maven-wrapper

set -e

MAVEN_WRAPPER_VERSION="3.2.0"
MAVEN_VERSION="3.9.6"
WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/${MAVEN_WRAPPER_VERSION}/maven-wrapper-${MAVEN_WRAPPER_VERSION}.jar"
MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.tar.gz"

# Determine base directory
BASEDIR=$(cd "$(dirname "$0")" && pwd)
WRAPPER_JAR="${BASEDIR}/.mvn/wrapper/maven-wrapper.jar"
MAVEN_HOME="${BASEDIR}/.mvn/maven"

# Download wrapper jar if not present
if [ ! -f "${WRAPPER_JAR}" ]; then
    mkdir -p "$(dirname "${WRAPPER_JAR}")"
    echo "Downloading Maven Wrapper..."
    curl -sL -o "${WRAPPER_JAR}" "${WRAPPER_URL}" || {
        echo "Failed to download Maven Wrapper"
        exit 1
    }
fi

# Download Maven if not present
if [ ! -d "${MAVEN_HOME}" ]; then
    echo "Downloading Maven ${MAVEN_VERSION}..."
    mkdir -p "${MAVEN_HOME}"
    curl -sL "${MAVEN_URL}" | tar xz -C "${MAVEN_HOME}" --strip-components=1
fi

# Run Maven
exec "${MAVEN_HOME}/bin/mvn" "$@"
