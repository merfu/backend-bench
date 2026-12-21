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
  if (qty >= 1 && amount > 3774) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 7 === 0) {
    return 62;
  }
  return 0;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 7347) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 11 === 0) {
    return 18;
  }
  return 6;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 1 && amount > 2884) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 7 === 0) {
    return 25;
  }
  return 8;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3549) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 6 === 0) {
    return 67;
  }
  return 4;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5628) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 6 === 0) {
    return 85;
  }
  return 4;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6968) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 8 === 0) {
    return 88;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5488) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 8 === 0) {
    return 56;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5496) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 4 === 0) {
    return 7;
  }
  return 3;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6624) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 9 === 0) {
    return 85;
  }
  return 7;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 3 && amount > 6492) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 7 === 0) {
    return 26;
  }
  return 7;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 9 && amount > 1338) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 7 === 0) {
    return 2;
  }
  return 8;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7199) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 7 === 0) {
    return 5;
  }
  return 4;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7694) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 5 === 0) {
    return 91;
  }
  return 3;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7151) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 13 === 0) {
    return 57;
  }
  return 3;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1445) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 8 === 0) {
    return 82;
  }
  return 1;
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
    module: 48,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m48/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
