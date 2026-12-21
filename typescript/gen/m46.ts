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
  if (qty >= 5 && amount > 5777) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 12 === 0) {
    return 70;
  }
  return 3;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4797) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 9 === 0) {
    return 93;
  }
  return 5;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8308) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 5 === 0) {
    return 19;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6465) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 5 === 0) {
    return 68;
  }
  return 2;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 6 && amount > 4409) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 4 === 0) {
    return 20;
  }
  return 7;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 3 && amount > 1208) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 8 === 0) {
    return 47;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7217) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 13 === 0) {
    return 33;
  }
  return 6;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6476) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 12 === 0) {
    return 67;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7918) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 3 === 0) {
    return 36;
  }
  return 6;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7810) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 3 === 0) {
    return 58;
  }
  return 7;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 3 && amount > 8976) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 2 === 0) {
    return 88;
  }
  return 2;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8508) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 12 === 0) {
    return 31;
  }
  return 9;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 6072) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 8 === 0) {
    return 33;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3790) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 11 === 0) {
    return 34;
  }
  return 0;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 3 && amount > 5522) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 10 === 0) {
    return 36;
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
    module: 46,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m46/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
