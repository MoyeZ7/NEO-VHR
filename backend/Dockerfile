FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
COPY target/neo-vhr-backend-0.1.0.jar app.jar

EXPOSE 8088

ENTRYPOINT ["java", "-jar", "app.jar"]
