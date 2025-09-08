# Use JRE Alpine for smaller image
FROM eclipse-temurin:21-jre-alpine


WORKDIR /opt

# Copy application JAR
COPY target/*.jar app.jar


EXPOSE 80

ENTRYPOINT ["java", "-Duser.timezone=Africa/Harare", "-jar", "app.jar"]