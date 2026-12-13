# Use an official OpenJDK runtime as a base image
FROM eclipse-temurin:21-jre
# Set the working directory inside the container
WORKDIR /app
# Copy the application JAR file into the container
COPY target/videocall-0.0.1-SNAPSHOT.jar /app/videocall-0.0.1-SNAPSHOT.jar
# Expose Ports
EXPOSE 8081
# Run the application
ENTRYPOINT ["java","-jar","videocall-0.0.1-SNAPSHOT.jar"]