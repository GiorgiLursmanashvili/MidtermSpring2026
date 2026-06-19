#!/usr/bin/env sh
set -eu

# Thin wrapper over the Maven build. Use ./mvnw directly if you prefer.
exec ./mvnw -q -DskipTests compile
