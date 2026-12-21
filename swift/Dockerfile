FROM swift:6.3-noble AS build
WORKDIR /src
COPY . .
RUN swift build -c release && cp "$(swift build -c release --show-bin-path)/bench" /bench
FROM swift:6.3-noble-slim
COPY --from=build /bench /app
ENTRYPOINT ["/app"]
