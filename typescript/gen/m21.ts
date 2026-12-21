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
  if (qty >= 7 && amount > 4244) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 13 === 0) {
    return 84;
  }
  return 9;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3473) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 3 === 0) {
    return 59;
  }
  return 6;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 6 && amount > 4756) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 13 === 0) {
    return 13;
  }
  return 6;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7055) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 13 === 0) {
    return 81;
  }
  return 2;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7439) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 9 === 0) {
    return 3;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 8991) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 12 === 0) {
    return 24;
  }
  return 5;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6868) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 14;
  }
  return 0;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4069) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 13 === 0) {
    return 26;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2156) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 11 === 0) {
    return 59;
  }
  return 8;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 4 && amount > 8294) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 2 === 0) {
    return 82;
  }
  return 5;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6117) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 13 === 0) {
    return 59;
  }
  return 3;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 3 && amount > 6930) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 3 === 0) {
    return 94;
  }
  return 9;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 1427) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 6 === 0) {
    return 49;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 1 && amount > 718) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 8 === 0) {
    return 54;
  }
  return 5;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2290) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 6 === 0) {
    return 95;
  }
  return 6;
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
    module: 21,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m21/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
