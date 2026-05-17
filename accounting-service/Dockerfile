FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/accounting-service-1.0-SNAPSHOT.jar app.jar
EXPOSE 50053
ENTRYPOINT ["java", "-jar", "app.jar"]
