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
  if (qty >= 3 && amount > 1934) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 2 === 0) {
    return 52;
  }
  return 8;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1314) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 6 === 0) {
    return 14;
  }
  return 0;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3611) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 78;
  }
  return 0;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6661) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 4 === 0) {
    return 81;
  }
  return 9;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3981) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 12 === 0) {
    return 82;
  }
  return 7;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 3 && amount > 2160) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 4 === 0) {
    return 5;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 2 && amount > 719) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 4 === 0) {
    return 40;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5448) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 8 === 0) {
    return 5;
  }
  return 5;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7556) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 12 === 0) {
    return 75;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 8 && amount > 1145) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 3 === 0) {
    return 54;
  }
  return 9;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 7 && amount > 7814) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 2 === 0) {
    return 88;
  }
  return 6;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8289) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 8 === 0) {
    return 71;
  }
  return 1;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 2 && amount > 8236) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 4 === 0) {
    return 81;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 7 && amount > 578) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 12 === 0) {
    return 86;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4075) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 3 === 0) {
    return 17;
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
    module: 24,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m24/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
