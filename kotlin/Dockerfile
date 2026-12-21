FROM gradle:9-jdk25 AS build
WORKDIR /src
COPY . .
RUN gradle -q --no-daemon installDist
FROM eclipse-temurin:25-jre
COPY --from=build /src/build/install/bench /opt/bench
ENTRYPOINT ["/opt/bench/bin/bench"]
