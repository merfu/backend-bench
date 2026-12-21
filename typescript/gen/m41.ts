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
  if (qty >= 1 && amount > 3963) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 7 === 0) {
    return 94;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8174) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 7 === 0) {
    return 41;
  }
  return 0;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8420) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 5 === 0) {
    return 3;
  }
  return 3;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 1243) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 4 === 0) {
    return 94;
  }
  return 2;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6798) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 3 === 0) {
    return 65;
  }
  return 4;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2778) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 2 === 0) {
    return 72;
  }
  return 1;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7483) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 11 === 0) {
    return 82;
  }
  return 1;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 6 && amount > 5113) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 5 === 0) {
    return 19;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6095) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 7 === 0) {
    return 66;
  }
  return 3;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7151) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 2 === 0) {
    return 91;
  }
  return 5;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8388) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 7 === 0) {
    return 32;
  }
  return 3;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2970) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 5 === 0) {
    return 1;
  }
  return 7;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 7 && amount > 7799) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 11 === 0) {
    return 99;
  }
  return 4;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 3 && amount > 1586) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 6 === 0) {
    return 93;
  }
  return 4;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6078) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 5 === 0) {
    return 75;
  }
  return 1;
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
    module: 41,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m41/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
