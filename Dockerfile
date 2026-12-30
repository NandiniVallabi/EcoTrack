# ============================================================
# Stage 1: Build — Maven + JDK 17
# Uses official Maven image with Eclipse Temurin JDK 17
# ============================================================
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copy pom.xml first and download dependencies (layer caching)
# This layer only rebuilds when pom.xml changes — not on source changes
COPY pom.xml .
RUN mvn dependency:go-offline -B --no-transfer-progress

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests -B --no-transfer-progress

# ============================================================
# Stage 2: Runtime — JRE only (minimal image)
# ~70% smaller than full JDK image — no compiler, no source code
# ============================================================
FROM eclipse-temurin:17-jre-alpine

# Security: run as non-root user
RUN addgroup -S ecotrack && adduser -S ecotrack -G ecotrack

WORKDIR /app

# Copy only the built JAR from the builder stage
COPY --from=builder /app/target/ecotrack-ai-0.0.1-SNAPSHOT.jar app.jar

# Change ownership to non-root user
RUN chown ecotrack:ecotrack app.jar

USER ecotrack

EXPOSE 8080

# JVM tuning for containerized environments:
# - XX:+UseContainerSupport: respect container CPU/memory limits
# - XX:MaxRAMPercentage=75: use 75% of container memory for heap
# - Djava.security.egd: faster random number generation for Tomcat
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]