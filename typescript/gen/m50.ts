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
  if (qty >= 8 && amount > 2023) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 9 === 0) {
    return 36;
  }
  return 4;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 1948) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 4 === 0) {
    return 61;
  }
  return 4;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 5412) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 11 === 0) {
    return 77;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6140) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 4 === 0) {
    return 85;
  }
  return 4;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3317) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 7 === 0) {
    return 58;
  }
  return 7;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 5899) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 7 === 0) {
    return 23;
  }
  return 1;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1637) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 10 === 0) {
    return 59;
  }
  return 1;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2350) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 4 === 0) {
    return 77;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 8 && amount > 1088) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 2 === 0) {
    return 66;
  }
  return 9;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7266) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 13 === 0) {
    return 17;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 1749) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 13 === 0) {
    return 85;
  }
  return 2;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3280) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 3 === 0) {
    return 43;
  }
  return 0;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5470) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 6 === 0) {
    return 13;
  }
  return 1;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2418) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 9 === 0) {
    return 35;
  }
  return 8;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2426) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 9 === 0) {
    return 32;
  }
  return 2;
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
    module: 50,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m50/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
