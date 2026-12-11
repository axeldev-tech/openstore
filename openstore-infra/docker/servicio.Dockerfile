# syntax=docker/dockerfile:1
# Imagen de un microservicio compilada DENTRO de Docker: la máquina solo necesita Docker y git.
# Contexto de build: la raíz del repositorio. Uso: --build-arg SERVICIO=waste  (auth, catalog, waste, ...)

FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICIO
WORKDIR /src
COPY pom.xml .
COPY openstore-commons openstore-commons
COPY openstore-auth-service openstore-auth-service
COPY openstore-catalog-service openstore-catalog-service
COPY openstore-waste-service openstore-waste-service
COPY openstore-inventory-service openstore-inventory-service
COPY openstore-replenishment-service openstore-replenishment-service
COPY openstore-indicators-service openstore-indicators-service
# La caché de ~/.m2 se comparte entre los 6 builds: las dependencias se descargan una sola vez.
# Los tests ya corren en el CI de GitHub; aquí solo se empaqueta.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -pl openstore-${SERVICIO}-service -am package -DskipTests \
    && cp openstore-${SERVICIO}-service/target/openstore-${SERVICIO}-service-*.jar /src/app.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /src/app.jar app.jar
USER app
# Memoria acotada para que los 6 servicios quepan en una VM de 4 GB
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
