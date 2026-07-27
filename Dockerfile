
# Use an official Maven image with JDK 11 for build stage
FROM maven:3.8.6-openjdk-11 AS build

# Set the working directory
WORKDIR /app

# Copy the Maven project source code including pom.xml and settings.xml
COPY settings.xml /root/.m2/settings.xml

# Copy the entire project to the container
COPY . .

# Fetch all dependencies for caching
RUN mvn dependency:go-offline -B

# Build the application with Maven, skipping tests
RUN mvn clean package -DskipTests

# Runtime stage
FROM adoptopenjdk:11-jre-hotspot

# Set the working directory
WORKDIR /app

# Copy the compiled JAR file from the build stage
COPY --from=build /app/cart-service_web/target/*.jar /app/app.jar

# Expose the application port
EXPOSE 8084

# Command to run the application
CMD ["java", "-jar", "app.jar"]
