#!/bin/sh
# Maven Wrapper Script
# ----------------------------------------------------------------------------
MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$(pwd)}"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

if [ -r "$MAVEN_WRAPPER_JAR" ]; then
    :
else
    echo "Downloading Maven Wrapper..."
    curl -o "$MAVEN_WRAPPER_JAR" "$DOWNLOAD_URL" 2>/dev/null || wget -O "$MAVEN_WRAPPER_JAR" "$DOWNLOAD_URL"
fi

exec java -jar "$MAVEN_WRAPPER_JAR" "$@"
