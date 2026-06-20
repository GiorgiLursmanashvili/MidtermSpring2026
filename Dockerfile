# syntax=docker/dockerfile:1

# --- Build stage: compile, test, and package the runnable jar from source ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src

# Resolve dependencies first so this layer is cached when only source changes.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Build (runs the JUnit tests) and produce target/uno-1.0.0.jar.
COPY src ./src
RUN mvn -q -B package

# --- Runtime stage: only a JRE plus the application jar ---
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/uno-1.0.0.jar app.jar

# Default to a short, non-interactive bot game. Override args at run time, e.g.
#   docker run --rm uno:1.0 --bots 4 --games 2
#   docker run --rm -it uno:1.0 --human --bots 2
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--bots", "3", "--games", "1", "--quiet"]
