FROM gradle:8.10.2-jdk17 AS build
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src
RUN gradle --no-daemon installDist

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/install/server/ ./
EXPOSE 8080
ENTRYPOINT ["./bin/server"]
