import asyncio
import os
from collections import Counter
from contextlib import asynccontextmanager

import httpx
import orjson
from fastapi import FastAPI, HTTPException
from fastapi.responses import PlainTextResponse, Response

from gen import ROUTERS

UPSTREAM = os.getenv("UPSTREAM_URL", "http://localhost:9000")


@asynccontextmanager
async def lifespan(app: FastAPI):
    limits = httpx.Limits(max_connections=400, max_keepalive_connections=400)
    async with httpx.AsyncClient(limits=limits, timeout=30, trust_env=False) as client:
        app.state.client = client
        yield


app = FastAPI(lifespan=lifespan)
for router in ROUTERS:
    app.include_router(router)


def analyze(pages):
    by_category, by_status, customers = Counter(), Counter(), Counter()
    amounts = []
    for page in pages:
        for o in page:
            amount = o["amount_cents"]
            amounts.append(amount)
            by_category[o["category"]] += amount
            by_status[o["status"]] += 1
            customers[o["customer"]] += amount
    amounts.sort()
    n = len(amounts)
    top = sorted(customers.items(), key=lambda kv: (-kv[1], kv[0]))[:5]
    return {
        "orders": n,
        "total_cents": sum(amounts),
        "by_category": by_category,
        "by_status": by_status,
        "top_customers": [{"customer": c, "total_cents": t} for c, t in top],
        "p95_amount_cents": amounts[(n * 95 + 99) // 100 - 1] if n else 0,
    }


@app.get("/health")
async def health():
    return PlainTextResponse("ok")


@app.get("/report")
async def report():
    async def fetch(page):
        res = await app.state.client.get(f"{UPSTREAM}/orders?page={page}")
        res.raise_for_status()
        return orjson.loads(res.content)["orders"]

    try:
        pages = await asyncio.gather(*(fetch(p) for p in range(1, 11)))
    except httpx.HTTPError as e:
        raise HTTPException(502, str(e))
    return Response(orjson.dumps(analyze(pages)), media_type="application/json")
