FROM hexpm/elixir:1.20.2-erlang-29.0.3-ubuntu-resolute-20260707 AS build
ENV MIX_ENV=prod LANG=C.UTF-8
WORKDIR /src
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates && mix local.hex --force && mix local.rebar --force
COPY . .
RUN mix deps.get && mix release
FROM ubuntu:resolute
ENV LANG=C.UTF-8
RUN apt-get update && apt-get install -y --no-install-recommends libssl3t64 libncurses6 libstdc++6 && rm -rf /var/lib/apt/lists/*
COPY --from=build /src/_build/prod/rel/bench /app
CMD ["/app/bin/bench", "start"]
