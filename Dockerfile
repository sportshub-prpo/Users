# Multi-stage build of the users service (course T10, slide 22)

# 1. stage: build with Maven and the JDK
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests

# 2. stage: run with only the JRE and the built app
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/users-api/target/quarkus-app/lib/ lib/
COPY --from=build /src/users-api/target/quarkus-app/*.jar ./
COPY --from=build /src/users-api/target/quarkus-app/app/ app/
COPY --from=build /src/users-api/target/quarkus-app/quarkus/ quarkus/
EXPOSE 8085
USER 1001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "quarkus-run.jar"]
