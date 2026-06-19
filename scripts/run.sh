#!/usr/bin/env sh
set -eu

# Package a runnable jar via Maven, then run it.
./mvnw -q -DskipTests package
exec java -jar target/uno-1.0.0.jar "$@"
