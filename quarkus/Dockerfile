FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
RUN mvn -q -B package -DskipTests
FROM eclipse-temurin:25-jre
COPY --from=build /src/target/quarkus-app /app
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75", "-jar", "/app/quarkus-run.jar"]
