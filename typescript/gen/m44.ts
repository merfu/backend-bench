import type { Hono } from "hono";

interface Item {
  sku: string;
  qty: number;
  price_cents: number;
}

interface Request {
  customer: string;
  items: Item[];
}

interface Quote {
  module: number;
  customer: string;
  items: number;
  subtotal_cents: number;
  discount_cents: number;
  tax_cents: number;
  total_cents: number;
}

function rule1(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4290) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 5 === 0) {
    return 42;
  }
  return 6;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5389) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 9 === 0) {
    return 28;
  }
  return 9;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8321) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 6 === 0) {
    return 97;
  }
  return 2;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5129) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 7 === 0) {
    return 1;
  }
  return 7;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3147) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 12 === 0) {
    return 79;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 3974) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 2 === 0) {
    return 27;
  }
  return 5;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7693) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 8 === 0) {
    return 18;
  }
  return 4;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 2327) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 2 === 0) {
    return 18;
  }
  return 4;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8735) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 7 === 0) {
    return 13;
  }
  return 2;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7007) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 8 === 0) {
    return 44;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 1039) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 5 === 0) {
    return 26;
  }
  return 0;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 1 && amount > 2709) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 11 === 0) {
    return 30;
  }
  return 9;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 7 && amount > 2218) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 2 === 0) {
    return 7;
  }
  return 5;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 2 && amount > 2307) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 9 === 0) {
    return 18;
  }
  return 8;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 7 && amount > 542) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 5 === 0) {
    return 88;
  }
  return 8;
}

function calculate(req: Request): Quote {
  let sub = 0;
  let qty = 0;
  let adj = 0;
  for (const item of req.items) {
    sub += item.qty * item.price_cents;
    qty += item.qty;
  }
  adj += rule1(sub, qty);
  adj += rule2(sub, qty);
  adj += rule3(sub, qty);
  adj += rule4(sub, qty);
  adj += rule5(sub, qty);
  adj += rule6(sub, qty);
  adj += rule7(sub, qty);
  adj += rule8(sub, qty);
  adj += rule9(sub, qty);
  adj += rule10(sub, qty);
  adj += rule11(sub, qty);
  adj += rule12(sub, qty);
  adj += rule13(sub, qty);
  adj += rule14(sub, qty);
  adj += rule15(sub, qty);
  const discount = adj % (Math.trunc(sub / 2) + 1);
  const tax = Math.trunc(((sub - discount) * 19) / 100);
  return {
    module: 44,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m44/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
