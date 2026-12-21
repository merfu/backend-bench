#!/usr/bin/env python3
"""Erzeugt die "10k-Codebasis": 50 Fachmodule mit identischer Logik je Sprache (POST /m{i}/quote)."""
import pathlib, random, shutil

MODULES, RULES = 50, 15
rnd = random.Random(7)
# Konstanten je Regel: Mindestmenge, Mindestbetrag, Promille, Teiler, Bonus, Grundwert
SPEC = [[(rnd.randint(1, 9), rnd.randint(500, 9000), rnd.randint(1, 30), rnd.randint(2, 13),
          rnd.randint(1, 99), rnd.randint(0, 9)) for _ in range(RULES)] for _ in range(MODULES)]
root = pathlib.Path(__file__).parent


def out(path, text):
    p = root / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text)


def each(rules, fmt, sep="\n"):
    return sep.join(fmt.format(k=k, a=a, b=b, c=c, d=d, e=e, f=f) for k, (a, b, c, d, e, f) in enumerate(rules, 1))


def go(i, rules):
    fn = each(rules, """func m{I}Rule{k}(amount, qty int64) int64 {{
	if qty >= {a} && amount > {b} {{
		return amount * {c} / 1000
	}}
	if amount%{d} == 0 {{
		return {e}
	}}
	return {f}
}}
""".replace("{I}", str(i)))
    calls = each(rules, f"\tadj += m{i}Rule{{k}}(sub, qty)")
    return f"""package main

import (
	"encoding/json"
	"net/http"
)

type M{i}Item struct {{
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}}

type M{i}Request struct {{
	Customer string    `json:"customer"`
	Items    []M{i}Item `json:"items"`
}}

type M{i}Result struct {{
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}}

{fn}
func m{i}Calculate(req M{i}Request) M{i}Result {{
	var sub, qty, adj int64
	for _, it := range req.Items {{
		sub += it.Qty * it.Price
		qty += it.Qty
	}}
{calls}
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M{i}Result{{{i}, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}}
}}

func m{i}Handler(w http.ResponseWriter, r *http.Request) {{
	var req M{i}Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {{
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m{i}Calculate(req))
}}
"""


def rust(i, rules):
    fn = each(rules, """fn rule{k}(amount: i64, qty: i64) -> i64 {{
    if qty >= {a} && amount > {b} {{
        return amount * {c} / 1000;
    }}
    if amount % {d} == 0 {{
        return {e};
    }}
    {f}
}}
""")
    calls = each(rules, "    adj += rule{k}(sub, qty);")
    return f"""use axum::Json;
use serde::{{Deserialize, Serialize}};

#[derive(Deserialize)]
pub struct Item {{
    #[allow(dead_code)]
    sku: String,
    qty: i64,
    price_cents: i64,
}}

#[derive(Deserialize)]
pub struct Request {{
    customer: String,
    items: Vec<Item>,
}}

#[derive(Serialize)]
pub struct Quote {{
    module: u32,
    customer: String,
    items: usize,
    subtotal_cents: i64,
    discount_cents: i64,
    tax_cents: i64,
    total_cents: i64,
}}

{fn}
fn calculate(req: Request) -> Quote {{
    let sub: i64 = req.items.iter().map(|i| i.qty * i.price_cents).sum();
    let qty: i64 = req.items.iter().map(|i| i.qty).sum();
    let mut adj = 0;
{calls}
    let discount = adj % (sub / 2 + 1);
    let tax = (sub - discount) * 19 / 100;
    Quote {{
        module: {i},
        items: req.items.len(),
        customer: req.customer,
        subtotal_cents: sub,
        discount_cents: discount,
        tax_cents: tax,
        total_cents: sub - discount + tax,
    }}
}}

pub async fn quote(Json(req): Json<Request>) -> Json<Quote> {{
    Json(calculate(req))
}}
"""


def python(i, rules):
    fn = each(rules, """def rule{k}(amount: int, qty: int) -> int:
    if qty >= {a} and amount > {b}:
        return amount * {c} // 1000
    if amount % {d} == 0:
        return {e}
    return {f}

""")
    calls = each(rules, "    adj += rule{k}(sub, qty)")
    return f"""from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()


class Item(BaseModel):
    sku: str
    qty: int
    price_cents: int


class Request(BaseModel):
    customer: str
    items: list[Item]


class Quote(BaseModel):
    module: int
    customer: str
    items: int
    subtotal_cents: int
    discount_cents: int
    tax_cents: int
    total_cents: int


{fn}
def calculate(req: Request) -> Quote:
    sub = sum(i.qty * i.price_cents for i in req.items)
    qty = sum(i.qty for i in req.items)
    adj = 0
{calls}
    discount = adj % (sub // 2 + 1)
    tax = (sub - discount) * 19 // 100
    return Quote(module={i}, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m{i}/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
"""


def typescript(i, rules):
    fn = each(rules, """function rule{k}(amount: number, qty: number): number {{
  if (qty >= {a} && amount > {b}) {{
    return Math.trunc((amount * {c}) / 1000);
  }}
  if (amount % {d} === 0) {{
    return {e};
  }}
  return {f};
}}
""")
    calls = each(rules, "  adj += rule{k}(sub, qty);")
    return f"""import type {{ Hono }} from "hono";

interface Item {{
  sku: string;
  qty: number;
  price_cents: number;
}}

interface Request {{
  customer: string;
  items: Item[];
}}

interface Quote {{
  module: number;
  customer: string;
  items: number;
  subtotal_cents: number;
  discount_cents: number;
  tax_cents: number;
  total_cents: number;
}}

{fn}
function calculate(req: Request): Quote {{
  let sub = 0;
  let qty = 0;
  let adj = 0;
  for (const item of req.items) {{
    sub += item.qty * item.price_cents;
    qty += item.qty;
  }}
{calls}
  const discount = adj % (Math.trunc(sub / 2) + 1);
  const tax = Math.trunc(((sub - discount) * 19) / 100);
  return {{
    module: {i},
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  }};
}}

export function register(app: Hono): void {{
  app.post("/m{i}/quote", async (c) => {{
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {{
      return c.text("items fehlt", 400);
    }}
    return c.json(calculate(req));
  }});
}}
"""


def java(i, rules):
    fn = each(rules, """        static long rule{k}(long amount, long qty) {{
            if (qty >= {a} && amount > {b}) {{
                return amount * {c} / 1000;
            }}
            if (amount % {d} == 0) {{
                return {e};
            }}
            return {f};
        }}
""")
    calls = each(rules, "            adj += rule{k}(sub, qty);")
    return f"""package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M{i} {{
    public record M{i}Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {{}}

    public record M{i}Request(String customer, List<M{i}Item> items) {{}}

    public record M{i}Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {{}}

    @Service
    public static class M{i}Service {{
{fn}
        M{i}Quote calculate(M{i}Request req) {{
            long sub = 0, qty = 0, adj = 0;
            for (var item : req.items()) {{
                sub += item.qty() * item.priceCents();
                qty += item.qty();
            }}
{calls}
            long discount = adj % (sub / 2 + 1);
            long tax = (sub - discount) * 19 / 100;
            return new M{i}Quote({i}, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }}
    }}

    private final M{i}Service service;

    M{i}(M{i}Service service) {{
        this.service = service;
    }}

    @PostMapping("/m{i}/quote")
    M{i}Quote quote(@RequestBody M{i}Request req) {{
        return service.calculate(req);
    }}
}}
"""


def kotlin(i, rules):
    fn = each(rules, """private fun m{I}Rule{k}(amount: Long, qty: Long): Long {{
    if (qty >= {a} && amount > {b}) {{
        return amount * {c} / 1000
    }}
    if (amount % {d} == 0L) {{
        return {e}
    }}
    return {f}
}}
""".replace("{I}", str(i)))
    calls = each(rules, f"    adj += m{i}Rule{{k}}(sub, qty)")
    return f"""package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M{i}Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M{i}Request(val customer: String, val items: List<M{i}Item>)

@Serializable
data class M{i}Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

{fn}
private fun calculate(req: M{i}Request): M{i}Quote {{
    val sub = req.items.sumOf {{ it.qty * it.priceCents }}
    val qty = req.items.sumOf {{ it.qty }}
    var adj = 0L
{calls}
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M{i}Quote({i}, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}}

fun Route.m{i}() {{
    post("/m{i}/quote") {{
        call.respond(calculate(call.receive<M{i}Request>()))
    }}
}}
"""


def csharp(i, rules):
    fn = each(rules, """    static long Rule{k}(long amount, long qty)
    {{
        if (qty >= {a} && amount > {b})
        {{
            return amount * {c} / 1000;
        }}
        if (amount % {d} == 0)
        {{
            return {e};
        }}
        return {f};
    }}
""")
    calls = each(rules, "        adj += Rule{k}(sub, qty);")
    return f"""using System.Text.Json.Serialization;

namespace Gen;

public record M{i}Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M{i}Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M{i}Item> Items);

public record M{i}Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M{i}
{{
{fn}
    static M{i}Quote Calculate(M{i}Request req)
    {{
        long sub = 0, qty = 0, adj = 0;
        foreach (var item in req.Items)
        {{
            sub += item.Qty * item.PriceCents;
            qty += item.Qty;
        }}
{calls}
        var discount = adj % (sub / 2 + 1);
        var tax = (sub - discount) * 19 / 100;
        return new M{i}Quote({i}, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }}

    public static void Map(WebApplication app) => app.MapPost("/m{i}/quote", (M{i}Request req) => Calculate(req));
}}
"""


def quarkus(i, rules):
    base = java(i, rules)
    body = base[base.index("    public record"):base.index("    @Service")]
    inner = base[base.index("    public static class"):base.index("    private final")]
    return f"""package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import java.util.List;

@Path("/m{i}/quote")
public class M{i} {{
{body}    @ApplicationScoped
{inner}    private final M{i}Service service;

    M{i}(M{i}Service service) {{
        this.service = service;
    }}

    @POST
    public M{i}Quote quote(M{i}Request req) {{
        return service.calculate(req);
    }}
}}
"""


def scala(i, rules):
    fn = each(rules, """  private def rule{k}(amount: Long, qty: Long): Long =
    if qty >= {a} && amount > {b} then
      amount * {c} / 1000
    else if amount % {d} == 0 then
      {e}
    else
      {f}
""")
    calls = each(rules, "    adj += rule{k}(sub, qty)")
    return f"""package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M{i}:
  final case class Item(sku: String, qty: Long, price_cents: Long) derives Codec.AsObject

  final case class Request(customer: String, items: List[Item]) derives Codec.AsObject

  final case class Quote(
      module: Int,
      customer: String,
      items: Int,
      subtotal_cents: Long,
      discount_cents: Long,
      tax_cents: Long,
      total_cents: Long
  ) derives Codec.AsObject

{fn}
  private def calculate(req: Request): Quote =
    val sub = req.items.map(i => i.qty * i.price_cents).sum
    val qty = req.items.map(_.qty).sum
    var adj = 0L
{calls}
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    Quote({i}, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {{
    case r @ POST -> Root / "m{i}" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }}
"""


def elixir(i, rules):
    fn = each(rules, """  defp rule{k}(amount, qty) do
    cond do
      qty >= {a} and amount > {b} -> div(amount * {c}, 1000)
      rem(amount, {d}) == 0 -> {e}
      true -> {f}
    end
  end
""")
    calls = each(rules, "    adj = adj + rule{k}(sub, qty)")
    return f"""defmodule Bench.Gen.M{i}.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M{i}.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M{i} do
  alias __MODULE__.Item
  alias __MODULE__.Quote

{fn}
  def calculate(%{{"customer" => customer, "items" => raw}}) do
    items = Enum.map(raw, fn i -> %Item{{sku: i["sku"], qty: i["qty"], price_cents: i["price_cents"]}} end)
    sub = Enum.reduce(items, 0, fn i, acc -> acc + i.qty * i.price_cents end)
    qty = Enum.reduce(items, 0, fn i, acc -> acc + i.qty end)
    adj = 0
{calls}
    discount = rem(adj, div(sub, 2) + 1)
    tax = div((sub - discount) * 19, 100)

    %Quote{{
      module: {i},
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }}
  end
end
"""


def swift(i, rules):
    fn = each(rules, """private func m{I}Rule{k}(_ amount: Int, _ qty: Int) -> Int {{
    if qty >= {a} && amount > {b} {{
        return amount * {c} / 1000
    }}
    if amount % {d} == 0 {{
        return {e}
    }}
    return {f}
}}
""".replace("{I}", str(i)))
    calls = each(rules, f"    adj += m{i}Rule{{k}}(sub, qty)")
    return f"""import Hummingbird

struct M{i}Item: Codable {{
    let sku: String
    let qty: Int
    let price_cents: Int
}}

struct M{i}Request: Codable {{
    let customer: String
    let items: [M{i}Item]
}}

struct M{i}Quote: ResponseCodable {{
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}}

{fn}
private func calculate(_ req: M{i}Request) -> M{i}Quote {{
    let sub = req.items.reduce(0) {{ $0 + $1.qty * $1.price_cents }}
    let qty = req.items.reduce(0) {{ $0 + $1.qty }}
    var adj = 0
{calls}
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M{i}Quote(
        module: {i}, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}}

func registerM{i}(_ router: Router<BasicRequestContext>) {{
    router.post("m{i}/quote") {{ request, context -> M{i}Quote in
        calculate(try await request.decode(as: M{i}Request.self, context: context))
    }}
}}
"""


for d in ["quarkus/src/main/java/bench/gen", "scala/src/main/scala/bench/gen", "elixir/lib/gen",
          "swift/Sources/bench/gen", "rust/src/modules", "python/gen", "typescript/gen", "spring/src/main/java/bench/gen",
          "kotlin/src/main/kotlin/bench/gen", "dotnet/Gen"]:
    shutil.rmtree(root / d, ignore_errors=True)
ids = range(1, MODULES + 1)
for i in ids:
    r = SPEC[i - 1]
    out(f"go/gen_m{i}.go", go(i, r))
    out(f"rust/src/modules/m{i}.rs", rust(i, r))
    out(f"python/gen/m{i}.py", python(i, r))
    out(f"typescript/gen/m{i}.ts", typescript(i, r))
    out(f"spring/src/main/java/bench/gen/M{i}.java", java(i, r))
    out(f"kotlin/src/main/kotlin/bench/gen/M{i}.kt", kotlin(i, r))
    out(f"dotnet/Gen/M{i}.cs", csharp(i, r))
    out(f"quarkus/src/main/java/bench/gen/M{i}.java", quarkus(i, r))
    out(f"scala/src/main/scala/bench/gen/M{i}.scala", scala(i, r))
    out(f"elixir/lib/gen/m{i}.ex", elixir(i, r))
    out(f"swift/Sources/bench/gen/M{i}.swift", swift(i, r))

out("go/gen_routes.go", 'package main\n\nimport "net/http"\n\nfunc registerModules() {\n'
    + "".join(f'\thttp.HandleFunc("POST /m{i}/quote", m{i}Handler)\n' for i in ids) + "}\n")
out("rust/src/modules/mod.rs", "".join(f"mod m{i};\n" for i in ids)
    + "\nuse axum::{Router, routing::post};\n\npub fn routes<S: Clone + Send + Sync + 'static>(router: Router<S>) -> Router<S> {\n    router\n"
    + "".join(f'        .route("/m{i}/quote", post(m{i}::quote))\n' for i in ids) + "}\n")
out("python/gen/__init__.py", "".join(f"from . import m{i}\n" for i in ids)
    + "\nROUTERS = [" + ", ".join(f"m{i}.router" for i in ids) + "]\n")
out("typescript/gen/index.ts", 'import type { Hono } from "hono";\n' + "".join(f'import * as m{i} from "./m{i}.ts";\n' for i in ids)
    + "\nexport function registerModules(app: Hono): void {\n" + "".join(f"  m{i}.register(app);\n" for i in ids) + "}\n")
out("kotlin/src/main/kotlin/bench/gen/Routes.kt", "package bench.gen\n\nimport io.ktor.server.routing.Route\n\nfun Route.modules() {\n"
    + "".join(f"    m{i}()\n" for i in ids) + "}\n")
types = [f"M{i}{t}" for i in ids for t in ("Request", "Quote")]
out("dotnet/Gen/Routes.cs", "using System.Text.Json.Serialization;\n\nnamespace Gen;\n\n"
    + "".join(f"[JsonSerializable(typeof({t}))]\n" for t in types)
    + "public partial class GenJson : JsonSerializerContext;\n\npublic static class Routes\n{\n    public static void Map(WebApplication app)\n    {\n"
    + "".join(f"        M{i}.Map(app);\n" for i in ids) + "    }\n}\n")
out("scala/src/main/scala/bench/gen/Routes.scala", "package bench.gen\n\nimport cats.effect.IO\nimport cats.syntax.all.*\nimport org.http4s.HttpRoutes\n\nval moduleRoutes: HttpRoutes[IO] = List(\n"
    + ",\n".join(f"  M{i}.routes" for i in ids) + "\n).reduce(_ <+> _)\n")
out("elixir/lib/gen/routes.ex", "defmodule Bench.Gen.Routes do\n  def modules do\n    %{\n"
    + ",\n".join(f'      "m{i}" => Bench.Gen.M{i}' for i in ids) + "\n    }\n  end\nend\n")
out("swift/Sources/bench/gen/Routes.swift", "import Hummingbird\n\nfunc registerModules(_ router: Router<BasicRequestContext>) {\n"
    + "".join(f"    registerM{i}(router)\n" for i in ids) + "}\n")
