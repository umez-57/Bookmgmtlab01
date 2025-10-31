# syntax=docker/dockerfile:1

# ---------- Build Stage ----------
FROM maven:3.9.6-eclipse-temurin-8 AS builder
WORKDIR /app

# Copy Maven project descriptor and download dependencies first for better caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy application source
COPY src ./src

# Build the Spring Boot application (skip tests for faster image builds)
RUN mvn clean package -DskipTests

# ---------- Runtime Stage ----------
FROM eclipse-temurin:8-jre AS runtime
WORKDIR /app

# Copy the runnable jar from the builder stage
COPY --from=builder /app/target/book-management-1.0.0.jar app.jar

# Expose the application port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
