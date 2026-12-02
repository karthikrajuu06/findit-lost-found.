# Stage 1: Build the Spring Boot fat JAR using Maven + Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Cache Maven dependencies before copying source code
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copy application source and package JAR (tests require a live DB so skip during image build)
COPY src/ src/
RUN mvn clean package -DskipTests -B

# Stage 2: Lightweight Java 21 JRE runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as non-root user for container security
RUN addgroup -S findit && adduser -S findit -G findit

COPY --from=builder /app/target/findit-api-0.0.1-SNAPSHOT.jar app.jar
RUN chown findit:findit app.jar

USER findit

EXPOSE 8080

# Spring Boot binds to 0.0.0.0 and reads Render's PORT via application.properties
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
