FROM rust:1-slim-bookworm AS build
WORKDIR /src
COPY . .
RUN cargo build --release
FROM debian:bookworm-slim
COPY --from=build /src/target/release/bench /app
ENTRYPOINT ["/app"]
