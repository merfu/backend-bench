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
  if (qty >= 5 && amount > 2585) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 3 === 0) {
    return 1;
  }
  return 6;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2424) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 8 === 0) {
    return 74;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 7 && amount > 5076) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 11 === 0) {
    return 78;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 7 && amount > 7910) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 9 === 0) {
    return 37;
  }
  return 5;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6282) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 10 === 0) {
    return 72;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 5775) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 13 === 0) {
    return 64;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5415) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 10 === 0) {
    return 39;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6676) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 5 === 0) {
    return 12;
  }
  return 5;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 4475) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 5 === 0) {
    return 55;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1277) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 11 === 0) {
    return 64;
  }
  return 4;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5618) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 11 === 0) {
    return 56;
  }
  return 8;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 9 && amount > 7546) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 9 === 0) {
    return 46;
  }
  return 0;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7923) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 12 === 0) {
    return 9;
  }
  return 8;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2121) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 7 === 0) {
    return 65;
  }
  return 6;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3026) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 5 === 0) {
    return 54;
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
    module: 32,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m32/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
