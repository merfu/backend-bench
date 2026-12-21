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
  if (qty >= 1 && amount > 5012) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 11 === 0) {
    return 32;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 3 && amount > 1321) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 13 === 0) {
    return 92;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5302) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 10 === 0) {
    return 91;
  }
  return 7;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 4662) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 2 === 0) {
    return 92;
  }
  return 0;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1492) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 12 === 0) {
    return 88;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6872) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 6 === 0) {
    return 94;
  }
  return 9;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8468) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 2 === 0) {
    return 41;
  }
  return 5;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8197) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 4 === 0) {
    return 19;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3187) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 8 === 0) {
    return 62;
  }
  return 6;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 8 && amount > 4956) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 11 === 0) {
    return 43;
  }
  return 4;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1493) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 12 === 0) {
    return 91;
  }
  return 9;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 753) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 4 === 0) {
    return 77;
  }
  return 4;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4532) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 8 === 0) {
    return 88;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7893) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 13 === 0) {
    return 1;
  }
  return 5;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4891) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 4 === 0) {
    return 76;
  }
  return 0;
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
    module: 25,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m25/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
