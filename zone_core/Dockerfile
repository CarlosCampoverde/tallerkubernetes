FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Copiar el JAR compilado del target
COPY target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
