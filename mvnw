#!/bin/sh
MAVEN_PROJECTBASEDIR=$(cd "$(dirname "$0")" && pwd)
WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Maven wrapper jar not found: $WRAPPER_JAR"
    exit 1
fi

MAVEN_OPTS="-Dmaven.multiModuleProjectDirectory=$MAVEN_PROJECTBASEDIR $MAVEN_OPTS"
export MAVEN_OPTS
exec java -Dmaven.multiModuleProjectDirectory="$MAVEN_PROJECTBASEDIR" -classpath "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"
