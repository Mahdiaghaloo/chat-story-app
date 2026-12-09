#!/bin/sh
APP_BASE_NAME=`basename "$0"`
DIRNAME=`dirname "$0"`
if [ "$DIRNAME" = "" ]; then
    DIRNAME=.
fi
APP_HOME=`cd "$DIRNAME" && pwd`
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
JAVA_EXE="java"
which java >/dev/null 2>&1 || JAVA_EXE=""
if [ -n "$JAVA_HOME" ]; then
    JAVA_EXE="$JAVA_HOME/bin/java"
fi
exec "$JAVA_EXE" $DEFAULT_JVM_OPTS -jar "$CLASSPATH" "$@"
