# STAGE 1: Build the application
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy pom.xml and download dependencies first (for better caching)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the rest of the source code and build
COPY src/ ./src/
RUN mvn clean package -DskipTests

# STAGE 2: Create the final, lightweight image
FROM openjdk:17-slim
WORKDIR /app

# Expose the port your app runs on
EXPOSE 8081

# Copy the built .jar file from the 'builder' stage
# Make sure the .jar file name is correct
COPY --from=builder /app/target/art-gallery-0.0.1-SNAPSHOT.jar app.jar

# Set the command to run your application
ENTRYPOINT ["java", "-jar", "app.jar"]