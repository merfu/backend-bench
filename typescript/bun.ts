import cluster from "node:cluster";
import { app } from "./app.ts";

declare const Bun: { serve(options: object): unknown };

if (cluster.isPrimary) {
  for (let i = 0; i < Number(process.env.WORKERS ?? 2); i++) cluster.fork();
} else {
  Bun.serve({ fetch: app.fetch, port: Number(process.env.PORT ?? 8080), reusePort: true });
}
