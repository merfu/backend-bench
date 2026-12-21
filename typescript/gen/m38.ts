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
  if (qty >= 1 && amount > 6976) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 4 === 0) {
    return 38;
  }
  return 5;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 3 && amount > 3260) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 13 === 0) {
    return 40;
  }
  return 9;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 6 && amount > 6715) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 12 === 0) {
    return 46;
  }
  return 5;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 4 && amount > 6537) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 10 === 0) {
    return 48;
  }
  return 4;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1445) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 3 === 0) {
    return 73;
  }
  return 6;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4046) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 8 === 0) {
    return 64;
  }
  return 2;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1814) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 13 === 0) {
    return 30;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 3 && amount > 7761) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 8 === 0) {
    return 12;
  }
  return 0;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8354) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 5 === 0) {
    return 93;
  }
  return 5;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1024) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 11 === 0) {
    return 66;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 3 && amount > 5140) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 12 === 0) {
    return 8;
  }
  return 8;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6048) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 9 === 0) {
    return 2;
  }
  return 2;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 3 && amount > 6706) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 2 === 0) {
    return 57;
  }
  return 9;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3701) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 3 === 0) {
    return 70;
  }
  return 5;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8044) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 10 === 0) {
    return 81;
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
    module: 38,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m38/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
