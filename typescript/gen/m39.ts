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
  if (qty >= 7 && amount > 1834) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 2 === 0) {
    return 93;
  }
  return 5;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7399) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 9 === 0) {
    return 85;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6126) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 12 === 0) {
    return 4;
  }
  return 3;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7829) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 3 === 0) {
    return 19;
  }
  return 9;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7321) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 10 === 0) {
    return 31;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6993) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 3 === 0) {
    return 30;
  }
  return 2;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2339) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 6 === 0) {
    return 84;
  }
  return 1;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4621) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 9 === 0) {
    return 30;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 8 && amount > 4211) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 11 === 0) {
    return 90;
  }
  return 1;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 9 && amount > 1814) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 8 === 0) {
    return 87;
  }
  return 1;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2700) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 10 === 0) {
    return 71;
  }
  return 8;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 8940) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 9 === 0) {
    return 88;
  }
  return 6;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3305) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 11 === 0) {
    return 61;
  }
  return 1;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 3 && amount > 6617) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 11 === 0) {
    return 8;
  }
  return 6;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1273) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 2 === 0) {
    return 2;
  }
  return 9;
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
    module: 39,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m39/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
