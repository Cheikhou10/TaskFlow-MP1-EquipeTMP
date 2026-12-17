# Étape 1 : construction de l'application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B clean verify

# Étape 2 : image d'exécution
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN mkdir -p /app/data /app/exports /app/logs

COPY --from=build /workspace/target/taskflow-*-all.jar /app/taskflow.jar

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
