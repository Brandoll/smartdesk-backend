# ============================================
# SmartDesk Backend - Multi-stage Docker Build
# ============================================

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Create non-root user for security
RUN groupadd -r smartdesk && useradd -r -g smartdesk smartdesk

COPY --from=build /app/target/*.jar app.jar

RUN chown smartdesk:smartdesk app.jar
USER smartdesk

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
