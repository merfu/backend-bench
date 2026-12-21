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
  if (qty >= 8 && amount > 3159) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 7 === 0) {
    return 77;
  }
  return 0;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 503) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 4 === 0) {
    return 69;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 6 && amount > 917) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 5 === 0) {
    return 79;
  }
  return 6;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 3 && amount > 4632) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 11 === 0) {
    return 47;
  }
  return 7;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 2389) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 9 === 0) {
    return 60;
  }
  return 7;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5609) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 4 === 0) {
    return 14;
  }
  return 5;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8341) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 13 === 0) {
    return 21;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3862) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 7 === 0) {
    return 19;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5383) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 3 === 0) {
    return 90;
  }
  return 4;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6508) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 4 === 0) {
    return 46;
  }
  return 3;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8736) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 12 === 0) {
    return 29;
  }
  return 9;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4422) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 8 === 0) {
    return 95;
  }
  return 3;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 4 && amount > 8980) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 7 === 0) {
    return 94;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5077) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 6 === 0) {
    return 25;
  }
  return 9;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7827) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 13 === 0) {
    return 45;
  }
  return 5;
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
    module: 3,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m3/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
