FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app
RUN useradd --system --uid 10001 --create-home appuser \
    && mkdir -p /app/logs \
    && chown appuser:appuser /app/logs
COPY --from=build --chown=appuser:appuser /workspace/target/*.jar /app/app.jar

EXPOSE 8081

USER appuser
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
