# Stage 1: Build stage with Maven
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests -B

# Stage 2: Runtime stage with minimal JRE
FROM eclipse-temurin:21-jre AS runtime

RUN apt-get update && \
    apt-get install -y --no-install-recommends \
    curl \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd -r appuser && useradd -r -g appuser appuser

WORKDIR /app

COPY --from=builder /build/target/analytics-service-0.0.2-SNAPSHOT.jar app.jar

RUN chown appuser:appuser app.jar

RUN mkdir -p /tmp /app/logs && \
    chown -R appuser:appuser /tmp /app/logs

USER appuser

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod
ENV SERVER_PORT=8080
ENV SERVER_TOMCAT_THREADS_MAX=200
ENV SERVER_TOMCAT_THREADS_MIN_SPARE=10

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
