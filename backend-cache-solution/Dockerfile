FROM openjdk:17-jdk-slim

WORKDIR /app

# Install curl for healthcheck
RUN apt-get update && apt-get install -y curl dos2unix && rm -rf /var/lib/apt/lists/*

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Fix line endings and make Maven wrapper executable
RUN dos2unix ./mvnw && chmod +x ./mvnw

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build application
RUN ./mvnw package -DskipTests

# Run application
EXPOSE 8081
EXPOSE 5006

# Use JAVA_TOOL_OPTIONS from environment for debug configuration
CMD ["java", "-jar", "target/thundering-herd-cache-solution-0.0.1-SNAPSHOT.jar"]
