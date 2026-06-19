#!/usr/bin/env sh
set -eu

# Compile via Maven, then run the game from the compiled classes.
./mvnw -q -DskipTests compile
exec java -cp target/classes Main "$@"
