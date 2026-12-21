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
  if (qty >= 1 && amount > 4267) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 2 === 0) {
    return 6;
  }
  return 2;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2218) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 9 === 0) {
    return 72;
  }
  return 0;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4506) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 6 === 0) {
    return 1;
  }
  return 7;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 2 && amount > 8740) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 10 === 0) {
    return 12;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 8263) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 3 === 0) {
    return 34;
  }
  return 3;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4280) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 12 === 0) {
    return 59;
  }
  return 7;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1757) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 12 === 0) {
    return 37;
  }
  return 0;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1769) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 4 === 0) {
    return 43;
  }
  return 4;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2686) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 9 === 0) {
    return 8;
  }
  return 7;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2130) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 5 === 0) {
    return 87;
  }
  return 7;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8962) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 9 === 0) {
    return 60;
  }
  return 7;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3764) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 3 === 0) {
    return 61;
  }
  return 0;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8019) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 10 === 0) {
    return 58;
  }
  return 4;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 7 && amount > 3937) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 5 === 0) {
    return 10;
  }
  return 9;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 2 && amount > 2822) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 10 === 0) {
    return 34;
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
    module: 8,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m8/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
