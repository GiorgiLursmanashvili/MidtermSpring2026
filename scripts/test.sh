#!/usr/bin/env sh
set -eu

# Run the test suite through the build tool (no manual classpath).
exec ./mvnw -q test
