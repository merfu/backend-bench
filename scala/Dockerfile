FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
RUN mvn -B -q package
FROM eclipse-temurin:25-jre
COPY --from=build /src/target/app.jar /app/app.jar
COPY --from=build /src/target/lib /app/lib
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75", "-cp", "/app/app.jar:/app/lib/*", "bench.Main"]
