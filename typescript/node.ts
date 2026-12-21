import cluster from "node:cluster";
import { serve } from "@hono/node-server";
import { app } from "./app.ts";

if (cluster.isPrimary) {
  for (let i = 0; i < Number(process.env.WORKERS ?? 2); i++) cluster.fork();
} else {
  serve({ fetch: app.fetch, port: Number(process.env.PORT ?? 8080) });
}
