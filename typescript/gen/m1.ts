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
  if (qty >= 6 && amount > 2971) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 12 === 0) {
    return 7;
  }
  return 1;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2042) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 11 === 0) {
    return 8;
  }
  return 8;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1114) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 8 === 0) {
    return 54;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1986) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 8 === 0) {
    return 8;
  }
  return 9;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4157) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 12 === 0) {
    return 75;
  }
  return 0;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1312) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 2 === 0) {
    return 72;
  }
  return 2;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7367) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 10 === 0) {
    return 16;
  }
  return 9;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 5 && amount > 3461) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 11 === 0) {
    return 74;
  }
  return 3;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2096) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 13 === 0) {
    return 9;
  }
  return 9;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3874) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 12 === 0) {
    return 69;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8128) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 9 === 0) {
    return 47;
  }
  return 4;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3445) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 5 === 0) {
    return 11;
  }
  return 9;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8611) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 7 === 0) {
    return 94;
  }
  return 7;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1699) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 10 === 0) {
    return 54;
  }
  return 2;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2990) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 9 === 0) {
    return 54;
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
    module: 1,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m1/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
