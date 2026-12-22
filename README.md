# backend-bench

Derselbe Backend-Service in 16 Varianten: Rust (axum), Go (net/http), Python (FastAPI), TypeScript (Hono auf Node und
Bun), Java 25 mit Spring Boot 4 (`spring-jdk` auf der JVM, `spring-aot` als Spring AOT + GraalVM Native Image), Kotlin (Ktor), .NET 10 (JIT und Native AOT), Quarkus (`quarkus-jdk`, `quarkus-aot`), Scala (http4s), TypeScript auf Deno,
Elixir (Bandit) und Swift (Hummingbird).

- `GET /report`: 10 Seiten parallel von einer lokalen Mock-API laden (5000 Bestellungen) und auswerten.
- `POST /m1..m50/quote`: generierte Fachmodule (`gen.py`), damit jede Codebasis rund 10k Zeilen hat.

**Ausfuehren:** GitHub -> Actions -> benchmark -> Run workflow. `smoke` laeuft bei jedem Push und prueft nur Build und
identische Ergebnisse. Ergebnisse samt Rating stehen in `results/RESULTS.md`.

**Einordnung:** Ein einzelner Workload auf einem geteilten GitHub-Runner; wenige Prozent Unterschied sind Rauschen.
Unter Last wird nur `/report` gemessen, die Module wirken auf Build, Start und Speicher.

**Bekannte Besonderheiten**

- `kotlin`: Die Werte in der Tabelle unten (9366 Fehler) sind ungueltig. Unter Last gingen die Ports aus. Inzwischen nutzt
  der Service den JDK-HttpClient statt Ktor CIO (Diagnoselauf ohne Fehler); ein voller Lauf dazu steht noch aus.
- `ts-bun` ruft die Upstream-API ueber `node:http` auf: Mit Buns `fetch` gingen unter Last die Ports aus (EADDRNOTAVAIL).
- `spring-aot` braucht je Request deutlich mehr CPU als `spring-jdk`. Ein Teil liegt an Jackson 3, dessen MethodHandles im
  Native Image langsam sind (oracle/graal#14445). Eine Gegenprobe mit Jackson 2 senkte die CPU-Zeit, schloss die Luecke
  aber nicht. Der Rest ist ungeklaert. `spring-aot` laeuft mit GraalVM Community (Serial GC, ohne PGO).
- Die Gewichte im Rating sind eine Setzung und stehen in `bench.py`.

<!-- results:start -->
## Benchmark-Ergebnisse

3 Runden, je 5+20s Warmup und 20s Messung, 32 parallele Clients, Mock-Latenz 5ms, Service: 2 CPUs / 1 GiB, Host: 4 CPUs. Mediane.

### Last (sortiert nach Req/s)

| Variante | Req/s | Req/s erste 5s | p50 ms | p99 ms | CPU ms/Req | CPU Kerne | RAM idle MiB | RAM Mittel | RAM Spitze | Fehler |
|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| ts-bun | 754 | 711 | 42.3 | 64.2 | 2.41 | 1.83 | 21 | 87 | 95 | 0 |
| rust | 666 | 663 | 47.0 | 81.3 | 2.85 | 1.89 | 1 | 55 | 62 | 0 |
| quarkus-jdk | 627 | 262 | 51.8 | 85.1 | 2.95 | 1.84 | 76 | 835 | 852 | 0 |
| dotnet | 598 | 122 | 52.4 | 91.1 | 3.06 | 1.83 | 25 | 111 | 133 | 0 |
| ts-deno | 524 | 494 | 76.6 | 109.6 | 3.49 | 1.85 | 43 | 240 | 257 | 0 |
| dotnet-aot | 429 | 409 | 71.4 | 120.7 | 4.49 | 1.92 | 15 | 90 | 101 | 0 |
| spring-jdk | 413 | 159 | 76.6 | 132.7 | 4.72 | 1.94 | 153 | 897 | 940 | 0 |
| ts-node | 385 | 329 | 78.9 | 112.2 | 5.18 | 1.99 | 139 | 335 | 341 | 0 |
| go | 380 | 384 | 79.9 | 188.4 | 5.22 | 1.98 | 2 | 37 | 51 | 0 |
| scala | 255 | 76 | 127.8 | 205.9 | 7.57 | 1.92 | 145 | 934 | 938 | 0 |
| elixir | 154 | 154 | 208.6 | 308.2 | 12.84 | 1.99 | 118 | 388 | 450 | 0 |
| quarkus-aot | 152 | 193 | 205.9 | 398.1 | 8.80 | 1.32 | 6 | 43 | 74 | 0 |
| swift | 138 | 137 | 230.7 | 306.8 | 14.64 | 2.00 | 4 | 91 | 94 | 0 |
| python | 92 | 21 | 317.6 | 822.4 | 22.41 | 2.02 | 121 | 206 | 208 | 0 |
| spring-aot | 72 | 74 | 453.1 | 742.1 | 23.24 | 1.64 | 37 | 115 | 166 | 0 |
| kotlin | 0 | 88 | 202.5 | 329.1 | 40377.29 | 2.02 | 81 | 500 | 500 | 9366 |

### Start, Kaltstart, Build (sortiert nach Kaltstart)

| Variante | Kaltstart 1 vCPU ms | Start ms | RAM nach Kaltstart MiB | Image MB | Build s | Codezeilen |
|---|--:|--:|--:|--:|--:|--:|
| rust | 114 | 108 | 3 | 29 | 53 | 9842 |
| go | 120 | 117 | 5 | 4 | 9 | 9750 |
| swift | 135 | 129 | 5 | 125 | 205 | 9352 |
| quarkus-aot | 151 | 139 | 15 | 30 | 137 | 9423 |
| dotnet-aot | 154 | 154 | 20 | 55 | 53 | 11616 |
| ts-bun | 196 | 173 | 28 | 116 | 1 | 10088 |
| spring-aot | 223 | 161 | 63 | 61 | 166 | 9372 |
| ts-deno | 310 | 240 | 47 | 74 | 1 | 10088 |
| dotnet | 539 | 467 | 27 | 98 | 11 | 11616 |
| ts-node | 852 | 523 | 148 | 82 | 1 | 10088 |
| elixir | 904 | 712 | 126 | 56 | 18 | 7545 |
| python | 1160 | 718 | 126 | 61 | 6 | 6805 |
| kotlin | 1708 | 833 | 105 | 149 | 49 | 9337 |
| quarkus-jdk | 1835 | 826 | 100 | 136 | 20 | 9423 |
| scala | 3028 | 1550 | 149 | 154 | 34 | 7562 |
| spring-jdk | 4995 | 2341 | 170 | 136 | 14 | 9372 |

### K8s ohne Autoscaling

Gewichte: rps 35%, p99 25%, cpu_ms 20%, ram_peak 20%

| Variante | Punkte |
|---|--:|
| ts-bun | 91 |
| rust | 84 |
| dotnet | 69 |
| quarkus-jdk | 66 |
| ts-deno | 57 |
| go | 55 |
| dotnet-aot | 54 |
| ts-node | 44 |
| spring-jdk | 43 |
| quarkus-aot | 30 |
| scala | 27 |
| swift | 26 |
| elixir | 18 |
| spring-aot | 14 |
| python | 13 |
| kotlin | 7 |

### K8s mit Autoscaling

Gewichte: start 25%, cpu_ms 25%, ram_peak 20%, rps 15%, first_rps 10%, image 5%

| Variante | Punkte |
|---|--:|
| rust | 86 |
| ts-bun | 76 |
| go | 73 |
| dotnet-aot | 56 |
| ts-deno | 50 |
| dotnet | 47 |
| quarkus-aot | 46 |
| quarkus-jdk | 41 |
| swift | 41 |
| ts-node | 32 |
| spring-aot | 28 |
| spring-jdk | 26 |
| scala | 17 |
| elixir | 16 |
| python | 14 |
| kotlin | 7 |

### Serverless

Gewichte: cold 50%, ram_cold 20%, image 15%, cpu_ms 15%

| Variante | Punkte |
|---|--:|
| rust | 85 |
| go | 82 |
| swift | 56 |
| dotnet-aot | 49 |
| quarkus-aot | 48 |
| ts-bun | 47 |
| ts-deno | 31 |
| spring-aot | 29 |
| dotnet | 25 |
| quarkus-jdk | 16 |
| ts-node | 15 |
| elixir | 11 |
| spring-jdk | 10 |
| python | 8 |
| scala | 7 |
| kotlin | 4 |

**Achtung, Fehler unter Last (Werte nur eingeschraenkt vergleichbar):** kotlin
<!-- results:end -->
