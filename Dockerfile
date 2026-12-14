# Compila el artefacto con Java 17 en una etapa aislada.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests \
    && cp target/franquicia-service-*.jar /workspace/app.jar

# Ejecuta la aplicación con una imagen JRE liviana y un usuario sin privilegios.
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build --chown=10001:10001 /workspace/app.jar app.jar

USER 10001:10001
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]