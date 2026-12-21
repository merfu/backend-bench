# backend-bench

Derselbe Backend-Service in 10 Varianten: Rust (axum), Go (net/http), Python (FastAPI), TypeScript (Hono auf Node und
Bun), Java 25 (Spring Boot 4, JVM und GraalVM Native), Kotlin (Ktor), .NET 10 (JIT und Native AOT).

- `GET /report`: 10 Seiten parallel von einer lokalen Mock-API laden (5000 Bestellungen) und auswerten.
- `POST /m1..m50/quote`: generierte Fachmodule (`gen.py`), damit jede Codebasis rund 10k Zeilen hat.

**Ausfuehren:** GitHub -> Actions -> benchmark -> Run workflow. `smoke` laeuft bei jedem Push und prueft nur Build und
identische Ergebnisse. Ergebnisse samt Rating stehen in `results/RESULTS.md`.

**Einordnung:** Ein einzelner Workload auf einem geteilten GitHub-Runner; wenige Prozent Unterschied sind Rauschen.
Unter Last wird nur `/report` gemessen, die Module wirken auf Build, Start und Speicher.
