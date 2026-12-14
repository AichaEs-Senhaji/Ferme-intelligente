FROM maven:3.9-eclipse-temurin-23 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:23-jre
WORKDIR /app

# Dossier dédié pour monter la clé Firebase en volume
RUN mkdir -p /app/secrets

COPY --from=build /app/target/*.jar app.jar

EXPOSE 3000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]