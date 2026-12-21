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
  if (qty >= 2 && amount > 5640) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 13 === 0) {
    return 45;
  }
  return 9;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7974) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 3 === 0) {
    return 35;
  }
  return 7;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1494) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 13 === 0) {
    return 40;
  }
  return 9;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5162) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 8 === 0) {
    return 86;
  }
  return 5;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 1 && amount > 8064) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 4 === 0) {
    return 79;
  }
  return 1;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 1465) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 6 === 0) {
    return 17;
  }
  return 3;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6905) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 9 === 0) {
    return 11;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7080) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 6 === 0) {
    return 18;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5061) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 8 === 0) {
    return 46;
  }
  return 6;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2972) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 4 === 0) {
    return 20;
  }
  return 3;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 4 && amount > 697) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 11 === 0) {
    return 24;
  }
  return 4;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 5 && amount > 567) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 8 === 0) {
    return 69;
  }
  return 5;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2556) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 10 === 0) {
    return 80;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6928) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 8 === 0) {
    return 51;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7060) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 5 === 0) {
    return 9;
  }
  return 3;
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
    module: 2,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m2/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
