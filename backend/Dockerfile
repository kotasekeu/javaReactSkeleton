FROM openjdk:17-jdk-slim

WORKDIR /app

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Copy project files
COPY pom.xml .
COPY src src

# Build the application
RUN mvn package -DskipTests

# Create final runtime image
FROM openjdk:17-jdk-slim

VOLUME /tmp

# Copy the built JAR
COPY --from=0 /app/target/*.jar app.jar

# Create non-root user
RUN addgroup --system spring && adduser --system spring --ingroup spring
USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]