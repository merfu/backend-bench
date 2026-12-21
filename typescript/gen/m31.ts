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
  if (qty >= 1 && amount > 8917) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 6 === 0) {
    return 11;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2931) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 3 === 0) {
    return 66;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7160) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 6 === 0) {
    return 36;
  }
  return 3;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5204) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 79;
  }
  return 9;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 4 && amount > 6834) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 10 === 0) {
    return 91;
  }
  return 5;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5475) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 9 === 0) {
    return 61;
  }
  return 4;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4469) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 5 === 0) {
    return 25;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6777) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 8 === 0) {
    return 2;
  }
  return 5;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 3 && amount > 4408) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 10 === 0) {
    return 42;
  }
  return 7;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5166) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 5 === 0) {
    return 38;
  }
  return 0;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3097) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 3 === 0) {
    return 78;
  }
  return 5;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 8 && amount > 1516) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 8 === 0) {
    return 57;
  }
  return 5;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4189) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 13 === 0) {
    return 20;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 6 && amount > 6274) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 12 === 0) {
    return 26;
  }
  return 9;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8983) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 13 === 0) {
    return 96;
  }
  return 7;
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
    module: 31,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m31/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
