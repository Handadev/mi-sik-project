# admin-statistics-agent-service Dockerfile
# Multi-stage build for optimized image size
# Build context: project root

# ==============================================
# Stage 1: Build
# ==============================================
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# Copy Gradle wrapper and build files
COPY admin-statistics-agent-service/gradlew .
COPY admin-statistics-agent-service/gradle gradle
COPY admin-statistics-agent-service/build.gradle .
COPY admin-statistics-agent-service/settings.gradle .

# Copy proto files (required for gRPC generation) - place in parent directory to match build.gradle srcDir '../proto'
COPY proto /proto

# Make gradlew executable
RUN chmod +x gradlew

# Download dependencies (cached layer)
RUN ./gradlew dependencies --no-daemon || true

# Copy source code
COPY admin-statistics-agent-service/src src

# Build application (skip tests for Docker build)
RUN ./gradlew bootJar --no-daemon -x test

# ==============================================
# Stage 2: Runtime
# ==============================================
FROM eclipse-temurin:21-jre-alpine

# Install required packages
RUN apk add --no-cache \
    curl \
    tzdata \
    && cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime \
    && echo "Asia/Seoul" > /etc/timezone \
    && apk del tzdata

# Create non-root user for security
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

WORKDIR /app

# Copy jar from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Change ownership
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose ports
# HTTP: 8085
EXPOSE 8085

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8085/actuator/health || exit 1

# JVM options for container environment
ENV JAVA_OPTS="-XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:InitialRAMPercentage=50.0 \
    -Djava.security.egd=file:/dev/./urandom"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
