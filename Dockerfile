# syntax=docker/dockerfile:1.7
# ============================================================================
# Shared Multi-stage Dockerfile for Pho Bo Duc Vong Gradle Mono-repo
# - Uses preinstalled Gradle 8.14 + JDK 21 (skips downloading gradle-bin.zip)
# - Shares a locked BuildKit Gradle cache across all microservices (no OOM)
# Usage:
#   docker build --build-arg MODULE_GRADLE_PATH=:api-gateway \
#                --build-arg MODULE_DIR=api-gateway .
# ============================================================================

FROM gradle:8.14-jdk21-alpine AS builder

USER root
WORKDIR /workspace

ENV GRADLE_USER_HOME=/cache/.gradle
ENV GRADLE_OPTS="-Xmx768m -XX:MaxMetaspaceSize=384m -Djava.net.preferIPv4Stack=true"

ARG MODULE_GRADLE_PATH
ARG MODULE_DIR

# Copy root build descriptors first for optimal layer caching
COPY settings.gradle build.gradle gradle.properties ./
COPY gradle ./gradle

# Copy module build descriptors
COPY common-lib/build.gradle ./common-lib/
COPY api-gateway/build.gradle ./api-gateway/
COPY services/auth-user-service/build.gradle ./services/auth-user-service/
COPY services/catalog-menu-service/build.gradle ./services/catalog-menu-service/
COPY services/order-pos-service/build.gradle ./services/order-pos-service/
COPY services/payment-voucher-service/build.gradle ./services/payment-voucher-service/
COPY services/kitchen-ops-service/build.gradle ./services/kitchen-ops-service/
COPY services/analytics-review-service/build.gradle ./services/analytics-review-service/

# Copy shared library and target module sources
COPY common-lib/src ./common-lib/src
COPY ${MODULE_DIR}/src ./${MODULE_DIR}/src

RUN --mount=type=cache,id=pdv-gradle-cache,target=/cache/.gradle,sharing=locked \
    gradle ${MODULE_GRADLE_PATH}:bootJar --no-daemon --no-parallel -x test \
    -Dorg.gradle.jvmargs="-Xmx768m -XX:MaxMetaspaceSize=384m -Djava.net.preferIPv4Stack=true"

# ----------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

ARG MODULE_DIR
COPY --from=builder /workspace/${MODULE_DIR}/build/libs/app.jar /app/app.jar

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=55.0 -XX:MaxMetaspaceSize=160m -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
