FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/apiwatch-backend-*.jar /app/app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
