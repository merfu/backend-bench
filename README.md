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
| rust | 428 | 427 | 73.5 | 127.2 | 4.61 | 1.97 | 1 | 55 | 59 | 0 |
| dotnet | 268 | 62 | 109.2 | 195.9 | 7.46 | 1.99 | 25 | 110 | 125 | 0 |
| ts-node | 188 | 152 | 171.0 | 222.7 | 10.82 | 2.01 | 139 | 306 | 311 | 0 |
| dotnet-aot | 187 | 183 | 165.9 | 265.6 | 10.79 | 2.00 | 15 | 81 | 97 | 0 |
| go | 170 | 172 | 184.7 | 382.0 | 11.85 | 2.00 | 2 | 37 | 49 | 0 |
| spring-jdk | 163 | 37 | 195.2 | 343.4 | 12.44 | 2.01 | 154 | 704 | 746 | 0 |
| ts-bun | 54 | 492 | 452.1 | 1593.4 | 62.00 | 2.02 | 16 | 44 | 56 | 1238 |
| kotlin | 43 | 32 | 746.0 | 1167.7 | 49.00 | 2.02 | 100 | 510 | 514 | 0 |
| python | 37 | 13 | 779.4 | 2452.2 | 56.60 | 2.03 | 122 | 226 | 227 | 0 |
| spring-aot | 30 | 32 | 1071.1 | 1654.0 | 63.86 | 1.82 | 37 | 137 | 175 | 0 |

### Start, Kaltstart, Build (sortiert nach Kaltstart)

| Variante | Kaltstart 1 vCPU ms | Start ms | RAM nach Kaltstart MiB | Image MB | Build s | Codezeilen |
|---|--:|--:|--:|--:|--:|--:|
| rust | 200 | 189 | 3 | 29 | 72 | 9842 |
| go | 214 | 200 | 5 | 4 | 16 | 9750 |
| dotnet-aot | 268 | 261 | 20 | 55 | 73 | 11616 |
| ts-bun | 298 | 294 | 21 | 116 | 1 | 10070 |
| spring-aot | 367 | 294 | 62 | 61 | 261 | 9372 |
| dotnet | 900 | 783 | 27 | 98 | 14 | 11616 |
| ts-node | 1662 | 925 | 148 | 82 | 2 | 10070 |
| python | 2520 | 1427 | 126 | 61 | 9 | 6805 |
| kotlin | 3614 | 1573 | 109 | 149 | 69 | 9337 |
| spring-jdk | 10419 | 4882 | 152 | 136 | 18 | 9372 |

### K8s ohne Autoscaling

Gewichte: rps 35%, p99 25%, cpu_ms 20%, ram_peak 20%

| Variante | Punkte |
|---|--:|
| rust | 97 |
| dotnet | 58 |
| go | 50 |
| dotnet-aot | 46 |
| ts-node | 41 |
| spring-jdk | 31 |
| ts-bun | 25 |
| spring-aot | 11 |
| python | 10 |
| kotlin | 10 |

### K8s mit Autoscaling

Gewichte: start 25%, cpu_ms 25%, ram_peak 20%, rps 15%, first_rps 10%, image 5%

| Variante | Punkte |
|---|--:|
| rust | 91 |
| go | 68 |
| dotnet-aot | 50 |
| ts-bun | 47 |
| dotnet | 40 |
| ts-node | 29 |
| spring-aot | 25 |
| spring-jdk | 18 |
| python | 12 |
| kotlin | 10 |

### Serverless

Gewichte: cold 50%, ram_cold 20%, image 15%, cpu_ms 15%

| Variante | Punkte |
|---|--:|
| rust | 87 |
| go | 81 |
| dotnet-aot | 48 |
| ts-bun | 38 |
| spring-aot | 30 |
| dotnet | 23 |
| ts-node | 14 |
| spring-jdk | 7 |
| python | 7 |
| kotlin | 5 |

**Achtung, Fehler unter Last (Werte nur eingeschraenkt vergleichbar):** ts-bun
<!-- results:end -->
