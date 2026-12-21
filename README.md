# backend-bench

Derselbe Backend-Service in Rust (axum), Go (net/http), Python (FastAPI), Java 25 (Spring Boot 4) und .NET 10
(Minimal API). `GET /report` laedt 10 Seiten parallel von einer lokalen Mock-API (5000 Bestellungen) und wertet sie aus.

**Ausfuehren:** GitHub -> Actions -> benchmark -> Run workflow. Lokal ist nichts zu installieren.
Ergebnisse landen in der Job-Zusammenfassung und in `results/RESULTS.md`.

**Einordnung:** Gemessen wird dieser eine Workload (I/O-Fan-out plus JSON-Parsing und Aggregation) auf einem
geteilten GitHub-Runner. Unterschiede von wenigen Prozent sind Rauschen.
