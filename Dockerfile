# Multi-stage Dockerfile for building Untech F-Key Hint Plugin
# Stage 1: Build the plugin
FROM gradle:8.5-jdk17 AS builder

# Set working directory
WORKDIR /plugin

# Configure Gradle to use public DNS for better repository access
ENV GRADLE_OPTS="-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=-Xmx2048m"

# Copy Gradle wrapper and configuration files
COPY gradlew ./
COPY gradle ./gradle
COPY settings.gradle.kts ./
COPY build.gradle.kts ./

# Verify the configuration and download dependencies
RUN echo "=== Checking configuration ===" && \
    cat build.gradle.kts | grep -E "(kotlin|intellij)" && \
    echo "" && \
    echo "=== Downloading dependencies ===" && \
    gradle dependencies --no-daemon --refresh-dependencies || true

# Copy source code
COPY src ./src

# Build the plugin
RUN echo "=== Building plugin ===" && \
    gradle clean buildPlugin --no-daemon --stacktrace

# Stage 2: Create a minimal image with just the built artifact
FROM alpine:latest

# Copy the built plugin ZIP from builder stage
COPY --from=builder /plugin/build/distributions/*.zip /output/

# Set the output directory as a volume
VOLUME ["/output"]

# Default command: list the built files
CMD ["sh", "-c", "ls -lh /output/*.zip && echo '\n✅ Plugin built successfully! Copy from /output/ directory'"]

