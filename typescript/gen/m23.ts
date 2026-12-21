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
  if (qty >= 9 && amount > 1788) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 9 === 0) {
    return 86;
  }
  return 1;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2440) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 8 === 0) {
    return 30;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8578) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 2 === 0) {
    return 62;
  }
  return 7;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8550) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 9 === 0) {
    return 22;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3127) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 7 === 0) {
    return 60;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5363) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 48;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1735) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 12 === 0) {
    return 47;
  }
  return 0;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1251) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 13 === 0) {
    return 43;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8432) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 4 === 0) {
    return 5;
  }
  return 3;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 7 && amount > 2579) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 3 === 0) {
    return 85;
  }
  return 5;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8274) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 10 === 0) {
    return 71;
  }
  return 3;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7630) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 8 === 0) {
    return 33;
  }
  return 8;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5237) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 7 === 0) {
    return 64;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8753) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 10 === 0) {
    return 45;
  }
  return 3;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2432) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 5 === 0) {
    return 41;
  }
  return 4;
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
    module: 23,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m23/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
