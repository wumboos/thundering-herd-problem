FROM openjdk:17-jdk-slim

WORKDIR /app

# Install Maven and curl
RUN apt-get update && \
    apt-get install -y curl wget && \
    wget https://archive.apache.org/dist/maven/maven-3/3.9.5/binaries/apache-maven-3.9.5-bin.tar.gz && \
    tar xzf apache-maven-3.9.5-bin.tar.gz && \
    mv apache-maven-3.9.5 /opt/maven && \
    rm apache-maven-3.9.5-bin.tar.gz && \
    rm -rf /var/lib/apt/lists/*

ENV MAVEN_HOME=/opt/maven
ENV PATH=$MAVEN_HOME/bin:$PATH

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src src
RUN mvn package -DskipTests

# Run application
EXPOSE 8082
EXPOSE 5007

# Use JAVA_TOOL_OPTIONS from environment for debug configuration
CMD ["java", "-jar", "target/thundering-herd-coalescing-0.0.1-SNAPSHOT.jar"]