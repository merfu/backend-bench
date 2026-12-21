import http from "node:http";
import { Hono } from "hono";
import { registerModules } from "./gen/index.ts";

interface Order {
  customer: string;
  category: string;
  status: string;
  amount_cents: number;
}

const upstream = process.env.UPSTREAM_URL ?? "http://localhost:9000";

function analyze(pages: Order[][]) {
  const byCategory: Record<string, number> = {};
  const byStatus: Record<string, number> = {};
  const customers = new Map<string, number>();
  const amounts: number[] = [];
  let total = 0;
  for (const page of pages) {
    for (const o of page) {
      total += o.amount_cents;
      amounts.push(o.amount_cents);
      byCategory[o.category] = (byCategory[o.category] ?? 0) + o.amount_cents;
      byStatus[o.status] = (byStatus[o.status] ?? 0) + 1;
      customers.set(o.customer, (customers.get(o.customer) ?? 0) + o.amount_cents);
    }
  }
  const top = [...customers]
    .sort((a, b) => b[1] - a[1] || (a[0] < b[0] ? -1 : 1))
    .slice(0, 5)
    .map(([customer, total_cents]) => ({ customer, total_cents }));
  amounts.sort((a, b) => a - b);
  const n = amounts.length;
  return {
    orders: n,
    total_cents: total,
    by_category: byCategory,
    by_status: byStatus,
    top_customers: top,
    p95_amount_cents: n > 0 ? amounts[Math.floor((n * 95 + 99) / 100) - 1] : 0,
  };
}

// Buns fetch verwendet Verbindungen unter dieser Last nicht zuverlaessig wieder (Ports gehen aus, HTTP 500).
// Bun nutzt deshalb node:http mit Keep-Alive-Agent, Node und Deno das eingebaute fetch.
const agent = new http.Agent({ keepAlive: true, maxSockets: 400, maxFreeSockets: 400 });
const viaNodeHttp = (url: string): Promise<Response> =>
  new Promise((resolve, reject) => {
    http
      .get(url, { agent }, (res) => {
        const chunks: Buffer[] = [];
        res.on("data", (c) => chunks.push(c));
        res.on("end", () => resolve(new Response(Buffer.concat(chunks), { status: res.statusCode })));
        res.on("error", reject);
      })
      .on("error", reject);
  });
const httpGet = "Bun" in globalThis ? viaNodeHttp : (url: string) => fetch(url);

async function fetchPage(page: number): Promise<Order[]> {
  const res = await httpGet(`${upstream}/orders?page=${page}`);
  if (!res.ok) throw new Error(`upstream ${res.status}`);
  return ((await res.json()) as { orders: Order[] }).orders;
}

export const app = new Hono();
app.get("/health", (c) => c.text("ok"));
app.get("/report", async (c) => {
  const pages = await Promise.all(Array.from({ length: 10 }, (_, i) => fetchPage(i + 1)));
  return c.json(analyze(pages));
});
registerModules(app);
